package com.groid.cinematics.compat.skarrier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Skarrier Mobs (only loaded with it installed). The Voidrake gets four more attacks ({@link VoidrakeMoves}) on top of its own breath, lunge and shot; both it and the Endorah ignore 60% of armor and toughness with every blow that is not a bite or swing ({@link ArmorIgnore}).
 * The Voidrake spawns more in the End by a biome modifier ({@code data/groidcinematics/forge/biome_modifier}); the Endorah has its own spawner here; their levels and stats
 * are the Auto Leveling and Boss Base Armor datapacks.
 */
public final class SkarrierCompat {
    private static final ResourceLocation VOIDRAKE = new ResourceLocation("skarrier_mobs", "voidrake"), ENDORAH = new ResourceLocation("skarrier_mobs", "endorah_body");

    private SkarrierCompat() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(SkarrierCompat.class);
        MinecraftForge.EVENT_BUS.register(ArmorIgnore.class);
    }

    private static final String NATURAL = "GroidNaturalEndorah", BINDING = "EndorahBindingTag", NEXT = "GroidEndorahNext";
    /** The Endorah's own spawner (it has no biome spawn: its body is huge, never despawns and brings its heads). */
    private static final int CHECK = 600, ONE_IN = 40, HOURS_BETWEEN = 1;
    private static final double SPACING = 400, LEAVE = 128;
    private static final java.util.Set<String> ISLANDS = java.util.Set.of("end_highlands", "end_midlands", "end_barrens", "small_end_islands");

    /**
     * Every 30 seconds a player on the End's outer islands has a 1 in 40 chance (about one Endorah per 20 minutes of play there) of one rising 60 to 100 blocks off,
     * on solid ground in an outer-island biome, if no other stands within 400 blocks, and then not again for an hour. It is spawned whole by the mod's own spawn
     * (the body brings its heads), and marked natural so it leaves with them when abandoned.
     */
    private static void spawner(net.minecraft.server.level.ServerLevel level) {
        if (level.dimension() != net.minecraft.world.level.Level.END || level.getGameTime() % CHECK != 0) return;
        var type = bodyType();
        if (type == null) return;
        for (net.minecraft.server.level.ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative() || !island(level, p.blockPosition()) || level.getRandom().nextInt(ONE_IN) != 0) continue;
            if (p.getPersistentData().getLong(NEXT) > level.getGameTime()) continue;
            if (!level.getEntities(p, p.getBoundingBox().inflate(SPACING), o -> o.getType() == type && o.isAlive()).isEmpty()) continue;
            for (int tries = 0; tries < 16; tries++) {
                double a = level.getRandom().nextDouble() * Math.PI * 2, r = 60 + level.getRandom().nextDouble() * 40;
                int x = (int) Math.floor(p.getX() + Math.cos(a) * r), z = (int) Math.floor(p.getZ() + Math.sin(a) * r);
                if (!level.hasChunk(x >> 4, z >> 4)) continue;
                int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(x, y, z);
                if (Math.abs(y - p.getY()) > 30 || !island(level, at) || !level.getBlockState(at.below()).isSolid() || !level.noCollision(type.getAABB(x + .5, y, z + .5))) continue;
                Entity body = type.spawn(level, at, net.minecraft.world.entity.MobSpawnType.EVENT);
                if (body == null) continue;
                body.getPersistentData().putBoolean(NATURAL, true);
                p.getPersistentData().putLong(NEXT, level.getGameTime() + 72000L * HOURS_BETWEEN);
                break;
            }
        }
    }

    private static boolean island(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos at) {
        return level.getBiome(at).unwrapKey().map(k -> k.location().getNamespace().equals("minecraft") && ISLANDS.contains(k.location().getPath())).orElse(false);
    }

    /** A natural body, and the heads bound to it, leave when nobody is near, like any mob that spawned on its own: the body itself never despawns. */
    @SubscribeEvent
    public static void tick(net.minecraftforge.event.TickEvent.LevelTickEvent e) {
        if (e.phase != net.minecraftforge.event.TickEvent.Phase.END || !(e.level instanceof net.minecraft.server.level.ServerLevel level)) return;
        spawner(level);
        if (level.getGameTime() % 200 != 7) return;
        java.util.List<Entity> bodies = new java.util.ArrayList<>();
        for (Entity o : level.getAllEntities()) if (o.getType() == bodyType() && o.getPersistentData().getBoolean(NATURAL)) bodies.add(o);
        for (Entity body : bodies) {
            if (level.getNearestPlayer(body, LEAVE) != null) continue;
            String id = body.getStringUUID();
            for (Entity o : level.getEntities(body, body.getBoundingBox().inflate(80), o -> id.equals(o.getPersistentData().getString(BINDING)))) o.discard();
            body.discard();
        }
    }

    private static net.minecraft.world.entity.EntityType<?> bodyType() {
        return ForgeRegistries.ENTITY_TYPES.getValue(ENDORAH);
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof Mob m) || !VOIDRAKE.equals(ForgeRegistries.ENTITY_TYPES.getKey(m.getType()))) return;
        GoalSelector goals = ObfuscationReflectionHelper.getPrivateValue(Mob.class, m, "f_21345_");
        if (goals == null || goals.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof VoidrakeMoves)) return;
        goals.addGoal(1, new VoidrakeMoves(m));
    }
}
