package com.groid.cinematics.compat.benstitans;

import com.groid.cinematics.CineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * Dagonzilla's natural rising: only once a Tremorzilla has fallen and woken it ({@link DagonAwake}) AND every Apex boss has fallen on the world ({@link com.groid.cinematics.wisp.ApexGate#worldApexLeft}), Overworld, around a
 * survival player far from spawn, off in the deep ocean. Never a second within 1024 blocks.
 */
public final class DagonSpawner {
    private DagonSpawner() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (level.getGameTime() % 1200 != 900) return;
        int chance = CineConfig.DAGONZILLA_SPAWN_CHANCE.get();
        if (chance <= 0 || !DagonAwake.isAwake(level) || com.groid.cinematics.wisp.ApexGate.worldApexLeft(level.getServer()) > 0 || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) return;
        double min = CineConfig.DAGONZILLA_SPAWN_DISTANCE.get();
        BlockPos spawn = level.getSharedSpawnPos();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative()) continue;
            double dx = p.getX() - spawn.getX(), dz = p.getZ() - spawn.getZ();
            if (dx * dx + dz * dz < min * min || level.random.nextInt(chance) != 0) continue;
            if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(1024), DagonBoss::isDagon).isEmpty()) continue;
            spawnNear(level, p, level.random, true);
        }
    }

    /** One rises 200 to 260 blocks off; null if no place was found. Also {@code /groid dagon spawn}. */
    public static @Nullable Entity spawnNear(ServerLevel level, ServerPlayer p, RandomSource rnd, boolean deepOceanOnly) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(DagonBoss.DAGON);
        if (type == null) return null;
        for (int tries = 0; tries < 16; tries++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = 200 + rnd.nextDouble() * 60;
            int x = (int) (p.getX() + Math.cos(a) * r), z = (int) (p.getZ() + Math.sin(a) * r);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            if (deepOceanOnly && !level.getBiome(new BlockPos(x, level.getSeaLevel() - 20, z)).is(BiomeTags.IS_DEEP_OCEAN)) continue;
            int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
            if (y <= level.getMinBuildHeight() + 1) continue;
            Entity e = type.spawn(level, new BlockPos(x, y, z), MobSpawnType.EVENT);
            if (e != null) return e;
        }
        return null;
    }
}
