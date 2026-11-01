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

    /** Most heads of one kind (main, melee, ranged; flying forms count with their ground kind) that may stand within {@link #HEAD_RANGE} blocks of each other. */
    private static final int HEADS_PER_KIND = 2;
    private static final double HEAD_RANGE = 48;
    private static boolean warned;

    private static String headKind(Entity e) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        if (id == null || !id.getNamespace().equals("skarrier_mobs") || !id.getPath().startsWith("endorah_head_")) return null;
        String k = id.getPath().substring("endorah_head_".length());
        return k.endsWith("_flying") ? k.substring(0, k.length() - "_flying".length()) : k;
    }

    /**
     * The Endorah's body re-spawns a head it cannot find (it looks for one class within a few blocks), and a head that is faster, further off or in its flying
     * form is not found: the heads pile up. A third head of a kind within reach of two is refused.
     */
    private static boolean tooManyHeads(Entity head, String kind) {
        int n = 0;
        for (Entity o : head.level().getEntities(head, head.getBoundingBox().inflate(HEAD_RANGE), o -> o.isAlive() && kind.equals(headKind(o)))) n++;
        return n >= HEADS_PER_KIND;
    }

    private static final double BODY_RANGE = 400;

    /**
     * A natural Endorah is rare by its weight, but its body never despawns and brings its heads, so a barren island fills up: no natural body while another stands
     * within {@link #BODY_RANGE} blocks of it.
     */
    @SubscribeEvent
    public static void natural(net.minecraftforge.event.entity.living.MobSpawnEvent.FinalizeSpawn e) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType());
        if (e.getSpawnType() != net.minecraft.world.entity.MobSpawnType.NATURAL || id == null || !id.equals(ENDORAH)) return;
        Mob body = e.getEntity();
        if (!body.level().getEntities(body, body.getBoundingBox().inflate(BODY_RANGE), o -> o.isAlive() && o.getType() == body.getType()).isEmpty()) e.setSpawnCancelled(true);
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent e) {
        String kind = e.getLevel().isClientSide ? null : headKind(e.getEntity());
        if (kind != null && tooManyHeads(e.getEntity(), kind)) {
            e.setCanceled(true);
            if (!warned) {
                warned = true;
                com.groid.cinematics.GroidCinematics.LOG.info("[skarrier] an Endorah head ({}) was refused: {} of its kind already stand within {} blocks (first time this session)", kind, HEADS_PER_KIND, (int) HEAD_RANGE);
            }
            return;
        }
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof Mob m) || !VOIDRAKE.equals(ForgeRegistries.ENTITY_TYPES.getKey(m.getType()))) return;
        GoalSelector goals = ObfuscationReflectionHelper.getPrivateValue(Mob.class, m, "f_21345_");
        if (goals == null || goals.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof VoidrakeMoves)) return;
        goals.addGoal(1, new VoidrakeMoves(m));
    }
}
