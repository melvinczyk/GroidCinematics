package com.groid.cinematics.boss;

import com.groid.cine.scene.SceneManager;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code /summon} plays no cutscenes: a mob that command puts into the world marks its spot for {@link #WINDOW} ticks, and a scene that starts
 * there in that time (its wake, its intro) is run out unseen ({@link SceneManager#quiet}), so the boss is let go in the state the scene would leave it.
 * Our own commands ({@code /groid <boss> intro}), spawn eggs and the world's own spawns still play theirs.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class SummonQuiet {
    /** Ticks a summoned mob's spot stays quiet, and how near a scene's anchor must be to it. */
    private static final int WINDOW = 200;
    private static final double NEAR = 16;

    private record Spot(ServerLevel level, Vec3 at, long until) {}

    private static final List<Spot> SPOTS = new ArrayList<>();
    /** The tick a {@code /summon} command began in (its mobs join in that same tick). */
    private static long summoning = Long.MIN_VALUE;

    private SummonQuiet() {}

    /** Registers the engine's say (once, from the mod's constructor). */
    public static void init() {
        SceneManager.quiet(s -> {
            for (Spot p : SPOTS) if (p.level == s.level && p.until > s.level.getGameTime() && p.at.distanceToSqr(s.anchor) <= NEAR * NEAR) return true;
            return false;
        });
    }

    /** A spot where scenes are not shown for the next while (as if a command had summoned a mob there). */
    public static void mark(ServerLevel level, Vec3 at) {
        SPOTS.add(new Spot(level, at, level.getGameTime() + WINDOW));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onCommand(CommandEvent event) {
        String line = event.getParseResults().getReader().getString().trim();
        if (line.startsWith("/")) line = line.substring(1);
        if (!(line.equals("summon") || line.startsWith("summon "))) return;
        summoning = event.getParseResults().getContext().getSource().getServer().getTickCount();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob m) || event.loadedFromDisk()) return;
        if (level.getServer().getTickCount() != summoning) return;
        SPOTS.add(new Spot(level, m.position(), level.getGameTime() + WINDOW));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SPOTS.isEmpty()) return;
        SPOTS.removeIf(p -> p.until <= p.level.getGameTime());
    }
}
