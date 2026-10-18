package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.CineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * The Tremorzilla's only natural spawn: the Overworld, around a survival player at least
 * {@link CineConfig#TREMORZILLA_SPAWN_DISTANCE} blocks from world spawn, a 1 in {@link CineConfig#TREMORZILLA_SPAWN_CHANCE}
 * chance a minute, never with another boss Tremorzilla within 512 blocks. It rises 44 to 58 blocks off (inside a scene's range, so the player sees it come), on the deep ocean floor
 * (natural spawns only; the command may use any floor), and {@link TremorBoss} crowns it: a natural spawn plays the sea scene.
 */
public final class TremorSpawner {
    private static final ResourceLocation TYPE = new ResourceLocation("alexscaves", "tremorzilla");

    private TremorSpawner() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (level.getGameTime() % 1200 != 600 || !CineConfig.on(CineConfig.TREMORZILLA)) return;
        int chance = CineConfig.TREMORZILLA_SPAWN_CHANCE.get();
        if (chance <= 0 || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) return;
        double min = CineConfig.TREMORZILLA_SPAWN_DISTANCE.get();
        BlockPos spawn = level.getSharedSpawnPos();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative()) continue;
            double dx = p.getX() - spawn.getX(), dz = p.getZ() - spawn.getZ();
            if (dx * dx + dz * dz < min * min) continue;
            if (level.random.nextInt(chance) != 0) continue;
            if (!level.getEntitiesOfClass(TremorzillaEntity.class, new AABB(p.blockPosition()).inflate(512), TremorBoss::isBoss).isEmpty()) continue;
            spawnNear(level, p, level.random, true);
        }
    }

    /** One rises near the player; null if no place was found. Also {@code /groid tremor spawn}. */
    public static @Nullable TremorzillaEntity spawnNear(ServerLevel level, ServerPlayer p, RandomSource rnd) {
        return spawnNear(level, p, rnd, false);
    }

    private static @Nullable TremorzillaEntity spawnNear(ServerLevel level, ServerPlayer p, RandomSource rnd, boolean deepOceanOnly) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(TYPE);
        if (type == null) return null;
        for (int tries = 0; tries < 12; tries++) {
            double a = rnd.nextDouble() * Math.PI * 2, r = 44 + rnd.nextDouble() * 14;
            int x = (int) (p.getX() + Math.cos(a) * r), z = (int) (p.getZ() + Math.sin(a) * r);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            if (deepOceanOnly && !level.getBiome(new BlockPos(x, level.getSeaLevel() - 20, z)).is(BiomeTags.IS_DEEP_OCEAN)) continue;
            int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
            if (y <= level.getMinBuildHeight() + 1) continue;
            Entity e = type.spawn(level, new BlockPos(x, y, z), MobSpawnType.EVENT);
            if (e instanceof TremorzillaEntity t) {
                t.setAge(0);
                if (deepOceanOnly) t.getPersistentData().putBoolean(TremorBoss.SEA, true);
                return t;
            }
        }
        return null;
    }
}
