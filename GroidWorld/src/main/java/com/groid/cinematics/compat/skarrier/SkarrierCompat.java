package com.groid.cinematics.compat.skarrier;

import net.minecraft.resources.ResourceLocation;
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
    private static final ResourceLocation VOIDRAKE = new ResourceLocation("skarrier_mobs", "voidrake");

    private SkarrierCompat() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(SkarrierCompat.class);
        MinecraftForge.EVENT_BUS.register(ArmorIgnore.class);
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof Mob m) || !VOIDRAKE.equals(ForgeRegistries.ENTITY_TYPES.getKey(m.getType()))) return;
        GoalSelector goals = ObfuscationReflectionHelper.getPrivateValue(Mob.class, m, "f_21345_");
        if (goals == null || goals.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof VoidrakeMoves)) return;
        goals.addGoal(1, new VoidrakeMoves(m));
    }
}
