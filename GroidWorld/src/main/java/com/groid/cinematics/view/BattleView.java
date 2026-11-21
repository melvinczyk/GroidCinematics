package com.groid.cinematics.view;

import com.groid.cine.scene.Ferry;
import com.groid.cine.scene.SceneManager;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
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
import net.minecraftforge.common.util.FakePlayer;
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
 * angle (point of view, behind, in front) and draws the viewed player's own HUD and, in the point of view, their arms and held items
 * ({@code view/client/ViewClient}, {@code ViewOverlay}, {@code ViewHands}); what other clients never have (hotbar, food, experience, attack charge,
 * effects) is sent here every {@link #HUD_EVERY} ticks. The viewed player's cutscenes are the viewers' too ({@link #watchers}, the engine's followers);
 * "X is watching you" and "X left" tell the viewed player.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class BattleView {
    private static final String TICKET = "groidcinematics:battleview";
    /** viewer -> viewed */
    private static final Map<UUID, UUID> VIEWING = new HashMap<>();
    private static final int HUD_EVERY = 2;
    /** Blocks the viewer's body may trail the viewed one before it is moved to them. */
    private static final double FOLLOW = 8;
    /** Where each viewer's client was last told their body is. */
    private static final Map<UUID, Vec3> TOLD = new HashMap<>();
    private static final GameProfile DUMMY = new GameProfile(UUID.nameUUIDFromBytes("groidcinematics:viewdummy".getBytes()), "ViewDummy");
    /** The dev dummy player ({@code /groid view dummy}), while one stands. */
    private static FakePlayer dummy;

    private BattleView() {}

    public static boolean viewing(ServerPlayer p) {
        return VIEWING.containsKey(p.getUUID());
    }

    /** The player being put back home now (their trip back is no travel of theirs). */
    private static UUID homing;

    /** Whether nothing {@code p} passes counts for their advancements: while they view, and on their way back ({@code view/mixin/ViewAdvancementsMixin}). */
    public static boolean quiet(ServerPlayer p) {
        return VIEWING.containsKey(p.getUUID()) || p.getUUID().equals(homing);
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("view")
                .then(Commands.literal("stop").executes(c -> stop(c.getSource())))
                .then(Commands.argument("player", EntityArgument.player()).executes(c -> start(c.getSource(),
                        EntityArgument.getPlayer(c, "player")))));
    }

    /**
     * {@code /groid view dummy [mob]}: for testing alone. A stand-in player (a Forge fake player, shown to clients as a real one) is made ahead of
     * the operator with a full hotbar, armor, food, experience, absorption and effects, and viewed; {@code mob} makes an armed zombie instead.
     * The dummy player goes when its view ends.
     */
    public static void devCommand(com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("view").then(Commands.literal("dummy")
                .executes(c -> dummyPlayer(c.getSource()))
                .then(Commands.literal("mob").executes(c -> dummyMob(c.getSource())))));
    }

    private static int dummyMob(CommandSourceStack s) {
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
    }

    private static int dummyPlayer(CommandSourceStack s) {
        if (!(s.getEntity() instanceof ServerPlayer p)) {
            s.sendFailure(Component.literal("The dummy is for a player"));
            return 0;
        }
        removeDummy();
        ServerLevel level = p.serverLevel();
        FakePlayer d = new FakePlayer(level, DUMMY) {
            // a fake player never ticks; its attack charge does, so its sword is raised in the view as a real player's is
            @Override
            public void tick() {
                attackStrengthTicker++;
            }
        };
        Vec3 at = p.position().add(p.getLookAngle().multiply(6, 0, 6));
        d.moveTo(at.x, p.getY(), at.z, p.getYRot() + 180, 10);
        d.setYHeadRot(p.getYRot() + 180);
        d.setGameMode(GameType.SURVIVAL);
        var inv = d.getInventory();
        ItemStack[] bar = {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 37), new ItemStack(Items.GOLDEN_APPLE, 5),
                new ItemStack(Items.COOKED_BEEF, 12), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.ENDER_PEARL, 3), new ItemStack(Items.TOTEM_OF_UNDYING),
                new ItemStack(Items.DIAMOND_PICKAXE)};
        bar[0].enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5);
        bar[8].setDamageValue(900);
        for (int i = 0; i < 9; i++) inv.setItem(i, bar[i]);
        inv.selected = 0;
        d.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        d.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        d.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        d.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        d.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        d.setHealth(13);
        d.setAbsorptionAmount(4);
        d.getFoodData().setFoodLevel(13);
        d.getFoodData().setSaturation(0);
        d.experienceLevel = 27;
        d.experienceProgress = 0.62f;
        d.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1));
        d.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 150, 0));
        d.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 2400, 1));
        d.addEffect(new MobEffectInstance(MobEffects.POISON, 2400, 0));
        d.addEffect(new MobEffectInstance(MobEffects.HUNGER, 2400, 0));
        level.getServer().getPlayerList().broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(d)));
        level.addNewPlayer(d);
        dummy = d;
        return start(s, d);
    }

    /** The dummy player swings its sword (for the dev test's mid-swing frame). */
    public static void dummySwing() {
        if (dummy != null) dummy.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
    }

    private static void removeDummy() {
        if (dummy == null) return;
        FakePlayer d = dummy;
        dummy = null;
        var server = d.getServer();
        d.serverLevel().removePlayerImmediately(d, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        if (server != null) server.getPlayerList().broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(d.getUUID())));
    }

    /** The dummy goes once nobody views it. */
    private static void dropDummyIfUnwatched() {
        if (dummy != null && !VIEWING.containsValue(dummy.getUUID())) removeDummy();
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
        UUID before = VIEWING.put(p.getUUID(), target.getUUID());
        if (before != null && !before.equals(target.getUUID())) {
            tell(p, before, false);
            SceneManager.drop(p);                                                                   // the old one's cutscene is not the new one's
        }
        if (!target.getUUID().equals(before)) tell(p, target.getUUID(), true);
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

    /** Removes {@code p}'s view, telling the one they watched; whether there was one. */
    private static boolean release(ServerPlayer p) {
        UUID was = VIEWING.remove(p.getUUID());
        TOLD.remove(p.getUUID());
        if (was != null) {
            tell(p, was, false);
            SceneManager.drop(p);                                                                   // a cutscene seen through their eyes ends with the view
        }
        return was != null;
    }

    /** Everyone viewing {@code target}: they see its cutscenes with it ({@code SceneManager.followers}). */
    public static List<ServerPlayer> watchers(ServerPlayer target) {
        if (VIEWING.isEmpty()) return List.of();
        var server = target.getServer();
        List<ServerPlayer> out = new ArrayList<>();
        if (server != null) for (var en : VIEWING.entrySet()) {
            if (!en.getValue().equals(target.getUUID())) continue;
            ServerPlayer v = server.getPlayerList().getPlayer(en.getKey());
            if (v != null) out.add(v);
        }
        return out;
    }

    /** Tells the player {@code watched} that {@code viewer} has started ({@code on}) or stopped watching them. */
    private static void tell(ServerPlayer viewer, UUID watched, boolean on) {
        var server = viewer.getServer();
        ServerPlayer w = server == null ? null : server.getPlayerList().getPlayer(watched);
        if (w == null || w == viewer || w.hasDisconnected()) return;
        String who = viewer.getGameProfile().getName();
        w.sendSystemMessage(on ? Component.literal(who + " is watching you").withStyle(ChatFormatting.YELLOW)
                : Component.literal(who + " left").withStyle(ChatFormatting.GRAY));
        CineNetwork.send(w, new CineNetwork.Watchers(watchers(w).size()));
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
        // the game moves a spectator's body to its camera on the server only; their client keeps it where it was, and only the chunk the camera is
        // in is drawn there. Carried along (a few blocks behind at most), their client loads the world round the one they view.
        // (the server puts the body at its camera every tick itself, so it is measured from where their client was last told it is)
        Vec3 told = TOLD.get(p.getUUID());
        if (p.level() != target.level() || told == null || told.distanceToSqr(target.position()) > FOLLOW * FOLLOW) {
            p.teleportTo((ServerLevel) target.level(), target.getX(), target.getY(), target.getZ(), p.getYRot(), p.getXRot());
            TOLD.put(p.getUUID(), target.position());
        }
        if (p.getCamera() != target) p.setCamera(target);
    }

    /** Ends the view and puts {@code p} back where they were. */
    public static void end(ServerPlayer p, String why) {
        boolean was = release(p);
        if (p.getPersistentData().contains(TICKET)) {
            p.setCamera(p);
            home(p);
        }
        if (was) {
            CineNetwork.send(p, new CineNetwork.ViewState(false, -1, ""));
            p.displayClientMessage(Component.literal(why), true);
        }
        dropDummyIfUnwatched();
    }

    private static void home(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompound(TICKET);
        p.getPersistentData().remove(TICKET);
        var server = p.getServer();
        if (server == null) return;
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(t.getString("dim"))));
        if (level == null) level = server.overworld();
        homing = p.getUUID();
        try {
            p.teleportTo(level, t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), t.getFloat("yaw"), t.getFloat("pitch"));
        } finally {
            homing = null;
        }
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
        List<MobEffectInstance> effects = new ArrayList<>(target.getActiveEffects());
        if (target instanceof ServerPlayer tp) {
            for (int i = 0; i < 9; i++) hotbar.add(tp.getInventory().getItem(i).copy());
            var food = tp.getFoodData();
            CineNetwork.send(p, new CineNetwork.ViewHud(hotbar, tp.getOffhandItem().copy(), tp.getInventory().selected, tp.gameMode.getGameModeForPlayer().getId(),
                    food.getFoodLevel(), food.getSaturationLevel(), tp.experienceLevel, tp.experienceProgress, tp.getAttackStrengthScale(0),
                    tp.getArmorValue(), tp.getAbsorptionAmount(), effects));
            return;
        }
        // a mob (the dev dummy): its main hand is the one slot, and it has no food or experience
        hotbar.add(target.getMainHandItem().copy());
        for (int i = 1; i < 9; i++) hotbar.add(ItemStack.EMPTY);
        CineNetwork.send(p, new CineNetwork.ViewHud(hotbar, target.getOffhandItem().copy(), 0, -1, -1, 0, 0, 0, 1, target.getArmorValue(),
                target.getAbsorptionAmount(), effects));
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
                TOLD.remove(en.getKey());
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
        boolean was = release(p);
        p.setCamera(p);
        if (p.getPersistentData().contains(TICKET)) {
            GameType mode = GameType.byId(p.getPersistentData().getCompound(TICKET).getInt("mode"));
            p.getPersistentData().remove(TICKET);
            p.setGameMode(mode);
        }
        if (was) CineNetwork.send(p, new CineNetwork.ViewState(false, -1, ""));
        dropDummyIfUnwatched();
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
        if (release(p) || p.getPersistentData().contains(TICKET)) {
            p.setCamera(p);
            home(p);
        }
    }

    /** A world closing: its dummy goes with it. */
    @SubscribeEvent
    public static void onStopping(net.minecraftforge.event.server.ServerStoppingEvent e) {
        if (dummy != null) dummy.serverLevel().removePlayerImmediately(dummy, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        dummy = null;
    }

    /** Back from a crash or a stop mid-view: home before anything else happens to them. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getPersistentData().contains(TICKET) && !VIEWING.containsKey(p.getUUID())) home(p);
    }
}
