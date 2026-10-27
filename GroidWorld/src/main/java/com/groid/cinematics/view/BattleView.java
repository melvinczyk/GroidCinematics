package com.groid.cinematics.view;

import com.groid.cine.scene.Ferry;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Battle view: {@code /view <player>} puts the viewer's camera on another player so a fight can be watched from the inside. The viewer is parked
 * as a spectator (unseen, unharmed, untargeted) and put back exactly where they were on {@code /view stop}; their way home is kept in their saved
 * data from the moment they leave (as {@link Ferry} does for scenes), so a crash or disconnect still brings them back. The client picks the
 * angle (point of view, behind, in front) and draws the viewed player's hotbar, held item, health and effects ({@code view/client/ViewClient}).
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class BattleView {
    private static final String TICKET = "groidcinematics:battleview";
    /** viewer -> viewed */
    private static final Map<UUID, UUID> VIEWING = new HashMap<>();
    private static final int HUD_EVERY = 4;

    private BattleView() {}

    public static boolean viewing(ServerPlayer p) {
        return VIEWING.containsKey(p.getUUID());
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("view")
                .then(Commands.literal("stop").executes(c -> stop(c.getSource())))
                .then(Commands.argument("player", EntityArgument.player()).executes(c -> start(c.getSource(),
                        EntityArgument.getPlayer(c, "player")))));
    }

    /** {@code /groid view dummy}: for testing alone, an armed zombie with effects is made ahead of the operator and viewed. */
    public static void devCommand(com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("view").then(Commands.literal("dummy").executes(c -> {
            CommandSourceStack s = c.getSource();
            if (!(s.getEntity() instanceof ServerPlayer p)) {
                s.sendFailure(Component.literal("The dummy is for a player"));
                return 0;
            }
            Zombie z = EntityType.ZOMBIE.create(p.serverLevel());
            Vec3 at = p.position().add(p.getLookAngle().multiply(6, 0, 6));
            z.moveTo(at.x, p.getY(), at.z, p.getYRot() + 180, 0);
            z.setCustomName(Component.literal("View Dummy"));
            z.setPersistenceRequired();
            z.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            z.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            z.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            z.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1));
            z.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 2400, 0));
            p.serverLevel().addFreshEntity(z);
            return start(s, z);
        })));
    }

    private static int stop(CommandSourceStack s) {
        if (!(s.getEntity() instanceof ServerPlayer p) || !viewing(p)) {
            s.sendFailure(Component.literal("You are not viewing anyone"));
            return 0;
        }
        end(p, "Back in your body");
        return 1;
    }

    private static int start(CommandSourceStack s, LivingEntity target) {
        if (!(s.getEntity() instanceof ServerPlayer p)) {
            s.sendFailure(Component.literal("Viewing is for a player"));
            return 0;
        }
        if (p == target) {
            s.sendFailure(Component.literal("You cannot view yourself"));
            return 0;
        }
        if (target instanceof ServerPlayer tp && viewing(tp)) {
            s.sendFailure(Component.literal(name(target) + " is watching someone else"));
            return 0;
        }
        if (!target.isAlive() || target.isSpectator()) {
            s.sendFailure(Component.literal(name(target) + " cannot be viewed right now"));
            return 0;
        }
        if (!viewing(p)) {
            if (Ferry.away(p) || p.getPersistentData().contains(TICKET) || !p.isAlive() || p.isSleeping()) {
                s.sendFailure(Component.literal("You cannot start viewing right now"));
                return 0;
            }
            leave(p);
        }
        VIEWING.put(p.getUUID(), target.getUUID());
        look(p, target);
        CineNetwork.send(p, new CineNetwork.ViewState(true, target.getId(), name(target)));
        hud(p, target);
        s.sendSuccess(() -> Component.literal("Viewing " + name(target) + ". Your body is safe. /view stop to return"), false);
        return 1;
    }

    /** Saves where {@code p} stands and makes them a spectator. */
    private static void leave(ServerPlayer p) {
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
    }

    private static String name(LivingEntity e) {
        return e.getName().getString();
    }

    /** The viewed player or, for the dev dummy, mob. */
    private static LivingEntity resolve(net.minecraft.server.MinecraftServer server, UUID id) {
        ServerPlayer pl = server.getPlayerList().getPlayer(id);
        if (pl != null) return pl;
        for (ServerLevel l : server.getAllLevels()) if (l.getEntity(id) instanceof LivingEntity le) return le;
        return null;
    }

    private static void look(ServerPlayer p, LivingEntity target) {
        if (p.level() != target.level()) p.teleportTo((ServerLevel) target.level(), target.getX(), target.getY(), target.getZ(), target.getYRot(), target.getXRot());
        if (p.getCamera() != target) p.setCamera(target);
    }

    /** Ends the view and puts {@code p} back where they were. */
    public static void end(ServerPlayer p, String why) {
        boolean was = VIEWING.remove(p.getUUID()) != null;
        if (p.getPersistentData().contains(TICKET)) {
            p.setCamera(p);
            home(p);
        }
        if (was) {
            CineNetwork.send(p, new CineNetwork.ViewState(false, -1, ""));
            p.displayClientMessage(Component.literal(why), true);
        }
    }

    private static void home(ServerPlayer p) {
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
    }

    private static void hud(ServerPlayer p, LivingEntity target) {
        List<ItemStack> hotbar = new ArrayList<>(9);
        if (target instanceof ServerPlayer tp) {
            for (int i = 0; i < 9; i++) hotbar.add(tp.getInventory().getItem(i).copy());
            CineNetwork.send(p, new CineNetwork.ViewHud(hotbar, tp.getOffhandItem().copy(), tp.getInventory().selected,
                    tp.getHealth(), tp.getMaxHealth(), tp.getFoodData().getFoodLevel(), tp.getArmorValue(), new ArrayList<>(tp.getActiveEffects())));
            return;
        }
        // a mob (the dev dummy): its main hand is the one slot, and it has no food
        hotbar.add(target.getMainHandItem().copy());
        for (int i = 1; i < 9; i++) hotbar.add(ItemStack.EMPTY);
        CineNetwork.send(p, new CineNetwork.ViewHud(hotbar, target.getOffhandItem().copy(), 0, target.getHealth(), target.getMaxHealth(), -1, target.getArmorValue(), new ArrayList<>(target.getActiveEffects())));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || VIEWING.isEmpty()) return;
        var server = e.getServer();
        for (var it = new ArrayList<>(VIEWING.entrySet()).iterator(); it.hasNext(); ) {
            var en = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(en.getKey());
            if (p == null) {
                VIEWING.remove(en.getKey());
                continue;
            }
            try {
                LivingEntity target = resolve(server, en.getValue());
                if (!p.isAlive() || p.hasDisconnected()) {
                    abort(p);
                } else if (target == null || !target.isAlive()) {
                    end(p, target == null ? "The viewed player left" : "The viewed player fell");
                } else {
                    // sneaking is vanilla's way out of a spectated player; /view stop is ours
                    look(p, target);
                    if (server.getTickCount() % HUD_EVERY == 0) hud(p, target);
                }
            } catch (RuntimeException ex) {
                GroidCinematics.LOG.warn("[view] ending {}'s view after an error", p.getGameProfile().getName(), ex);
                abort(p);
            }
        }
    }

    /**
     * Gets {@code p} out of a view without moving them (they are dead, or something has gone wrong): the camera back on themselves, their game mode
     * back, the saved way home dropped. A dead player respawns at their spawn point, so there is nowhere to put them back.
     */
    private static void abort(ServerPlayer p) {
        boolean was = VIEWING.remove(p.getUUID()) != null;
        p.setCamera(p);
        if (p.getPersistentData().contains(TICKET)) {
            GameType mode = GameType.byId(p.getPersistentData().getCompound(TICKET).getInt("mode"));
            p.getPersistentData().remove(TICKET);
            p.setGameMode(mode);
        }
        if (was) CineNetwork.send(p, new CineNetwork.ViewState(false, -1, ""));
    }

    /** The viewer dies (the void, {@code /kill}): the view ends where they are and they respawn as themselves. The viewed one dies: everyone watching is sent home. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && VIEWING.containsKey(p.getUUID())) abort(p);
        var server = e.getEntity().getServer();
        if (server == null) return;
        UUID dead = e.getEntity().getUUID();
        for (var en : new ArrayList<>(VIEWING.entrySet())) {
            if (!en.getValue().equals(dead)) continue;
            ServerPlayer v = server.getPlayerList().getPlayer(en.getKey());
            if (v != null) end(v, "The viewed player fell");
        }
    }

    /** A respawn with a way home still saved (a death that got past {@link #onDeath}): they come back as themselves. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getPersistentData().contains(TICKET)) {
            abort(p);
            CineNetwork.send(p, new CineNetwork.ViewState(false, -1, ""));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        // anyone watching this player is sent back
        var server = p.getServer();
        if (server != null) for (var en : new ArrayList<>(VIEWING.entrySet())) {
            if (!en.getValue().equals(p.getUUID())) continue;
            ServerPlayer v = server.getPlayerList().getPlayer(en.getKey());
            if (v != null) end(v, "The viewed player left");
        }
        if (VIEWING.remove(p.getUUID()) != null || p.getPersistentData().contains(TICKET)) {
            p.setCamera(p);
            home(p);
        }
    }

    /** Back from a crash or a stop mid-view: home before anything else happens to them. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getPersistentData().contains(TICKET) && !VIEWING.containsKey(p.getUUID())) home(p);
    }
}
