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
 * Where the Voidrake and the Endorah spawn in the End is the biome modifiers in {@code data/groidcinematics/forge/biome_modifier}; their levels and stats
 * are the Auto Leveling and Boss Base Armor datapacks.
 */
public final class SkarrierCompat {
    private static final ResourceLocation VOIDRAKE = new ResourceLocation("skarrier_mobs", "voidrake"), ENDORAH = new ResourceLocation("skarrier_mobs", "endorah_body");

    private SkarrierCompat() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(SkarrierCompat.class);
        MinecraftForge.EVENT_BUS.register(ArmorIgnore.class);
    }

    private static final String NATURAL = "GroidNaturalEndorah", BINDING = "EndorahBindingTag";
    /** A natural body keeps this far from another, and is gone (with its heads) once no player has been within {@link #LEAVE} blocks of it. */
    private static final double SPACING = 160, LEAVE = 128;

    /**
     * Placement of a natural Endorah (its body is huge, flies its heads round it and never despawns by itself): on solid ground, and not near another body, so a
     * barren island is not filled with them.
     */
    @SubscribeEvent
    public static void place(net.minecraftforge.event.entity.living.MobSpawnEvent.PositionCheck e) {
        if (e.getSpawnType() != net.minecraft.world.entity.MobSpawnType.NATURAL || !ENDORAH.equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType()))) return;
        Mob body = e.getEntity();
        boolean ground = body.level().getBlockState(body.blockPosition().below()).isSolid();
        boolean alone = body.level().getEntities(body, body.getBoundingBox().inflate(SPACING), o -> o.isAlive() && o.getType() == body.getType()).isEmpty();
        if (!ground || !alone) e.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    @SubscribeEvent
    public static void natural(net.minecraftforge.event.entity.living.MobSpawnEvent.FinalizeSpawn e) {
        if (e.getSpawnType() == net.minecraft.world.entity.MobSpawnType.NATURAL && ENDORAH.equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType()))) {
            e.getEntity().getPersistentData().putBoolean(NATURAL, true);
        }
    }

    /** A natural body, and the heads bound to it, leave when nobody is near, like any mob that spawned on its own: the body itself never despawns. */
    @SubscribeEvent
    public static void tick(net.minecraftforge.event.TickEvent.LevelTickEvent e) {
        if (e.phase != net.minecraftforge.event.TickEvent.Phase.END || !(e.level instanceof net.minecraft.server.level.ServerLevel level) || level.getGameTime() % 200 != 7) return;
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
