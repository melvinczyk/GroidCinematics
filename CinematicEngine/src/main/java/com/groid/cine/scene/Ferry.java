package com.groid.cine.scene;

import com.groid.cine.CinematicEngine;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Watching a scene from somewhere else: the Nether's boss filmed for players in the Overworld, a vision a thousand blocks away. The viewer is moved
 * to the scene's view point as a spectator (unseen, unharmed, untargeted, nothing in the world touched) and put back exactly where they were after:
 * the same level, place, facing, game mode and flight. Their way home is kept in their saved data from the moment they leave, so a crash, a
 * disconnect or a server stop mid-scene still brings them back (at their next login at the latest).
 */
@Mod.EventBusSubscriber(modid = CinematicEngine.MOD_ID)
public final class Ferry {
    private static final String TICKET = "cinematicengine:ferry";

    private Ferry() {}

    /** True while {@code p} is a ghost in a scene away from where they were. */
    public static boolean away(Player p) {
        return p.getPersistentData().contains(TICKET);
    }

    /** Takes {@code p} to the scene; false if they cannot go (dead, asleep, already away). */
    static boolean send(ServerPlayer p, ActiveScene s) {
        if (away(p) || !p.isAlive() || p.isSleeping()) return false;
        CompoundTag t = new CompoundTag();
        t.putString("dim", p.level().dimension().location().toString());
        t.putDouble("x", p.getX());
        t.putDouble("y", p.getY());
        t.putDouble("z", p.getZ());
        t.putFloat("yaw", p.getYRot());
        t.putFloat("pitch", p.getXRot());
        t.putInt("mode", p.gameMode.getGameModeForPlayer().getId());
        t.putBoolean("flying", p.getAbilities().flying);
        p.getPersistentData().put(TICKET, t);
        p.stopRiding();
        p.setGameMode(GameType.SPECTATOR);
        Vec3 v = s.viewPoint();
        p.teleportTo(s.level, v.x, v.y, v.z, s.yaw + 180, 0);
        p.setDeltaMovement(Vec3.ZERO);
        CinematicEngine.LOG.info("[cine] {} ferried to scene {} '{}' in {}", p.getGameProfile().getName(), s.id, s.key, s.level.dimension().location());
        return true;
    }

    /** Puts {@code p} back where they were before their scene (nothing if they never left). */
    public static void home(ServerPlayer p) {
        if (!away(p)) return;
        CompoundTag t = p.getPersistentData().getCompound(TICKET);
        p.getPersistentData().remove(TICKET);
        var server = p.getServer();
        if (server == null) return;
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(t.getString("dim"))));
        if (level == null) level = server.overworld();
        p.teleportTo(level, t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), t.getFloat("yaw"), t.getFloat("pitch"));
        GameType mode = GameType.byId(t.getInt("mode"));
        p.setGameMode(mode);
        if (mode.isCreative() || t.getBoolean("flying")) {
            p.getAbilities().flying = t.getBoolean("flying") && p.getAbilities().mayfly;
            p.onUpdateAbilities();
        }
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        CinematicEngine.LOG.info("[cine] {} ferried home to {}", p.getGameProfile().getName(), level.dimension().location());
    }

    /** A ghost leaving the game is put back first, so they are saved where they belong. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            SceneManager.leave(p);
            home(p);
        }
    }

    /** Back from a crash or a stop mid-scene: home before anything else happens to them. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && away(p) && !SceneManager.watching(p)) home(p);
    }
}
