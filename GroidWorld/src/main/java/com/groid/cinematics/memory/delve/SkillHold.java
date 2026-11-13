package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryRealm;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * A delve is fought on what you carry, not on your Passive Skill Tree (docs/delve/SKILL_HOLD.md). While a player is in a delve (a {@link Delve} run and the memory
 * realm), their learned skills are <b>held</b>: every skill's attribute modifiers are taken off, the learned list is emptied (so no event bonus reads it) and the
 * skill points set to 0 (so nothing can be learned meanwhile). What was learned and the points are written first, into the player's persisted data, which is saved
 * in the same file as the tree and survives death, logout and a crash. Out of the delve, by any road, the hold is given back exactly: the same skills, put back the
 * way Passive Skill Tree itself restores them at every login, and the points (plus any granted meanwhile).
 * <p>
 * Checked every second for every player, and at once on a dimension change, login and respawn, so no exit is missed. Curios slot bonuses are left in place (taking
 * them away would spill the slots). Reflection only: Passive Skill Tree is optional.
 */
public final class SkillHold {
    private static final String KEY = "groid_skill_hold";
    /** Set when a hold failed: no one is held again this session (giving back is always tried). */
    private static boolean broken;
    private static long lastWarn;

    private SkillHold() {}

    /** True when {@code p} should be fighting without their tree. */
    static boolean due(ServerPlayer p) {
        return p.level().dimension() == MemoryRealm.DIM && Delve.of(p) != null;
    }

    public static boolean held(Player p) {
        return persisted(p).contains(KEY);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p && p.tickCount % 20 == 0) check(p);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void changed(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) check(p);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) check(p);
    }

    /** After the realm's own logout (which ends the run), before the player file is saved: they are saved whole. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) check(p);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) check(p);
    }

    /** Holds or gives back as the player's place calls for. */
    public static void check(ServerPlayer p) {
        boolean due = due(p), held = held(p);
        if (due && !held && !broken) hold(p);
        else if (!due && held) restore(p);
    }

    // ------------------------------------------------------------------ hold

    static void hold(ServerPlayer p) {
        try {
            Object skills = skills(p);
            if (skills == null) return;
            @SuppressWarnings("unchecked") List<Object> learned = (List<Object>) skills.getClass().getMethod("getPlayerSkills").invoke(skills);
            int points = (int) skills.getClass().getMethod("getSkillPoints").invoke(skills);
            ListTag ids = new ListTag();
            for (Object s : learned) ids.add(StringTag.valueOf(s.getClass().getMethod("getId").invoke(s).toString()));
            CompoundTag hold = new CompoundTag();
            hold.put("skills", ids);
            hold.putInt("points", points);
            persisted(p).put(KEY, hold);                                                                // written before anything is taken
            skills.getClass().getMethod("setSkillPoints", int.class).invoke(skills, 0);
            for (Object s : learned) for (Object b : bonuses(s)) if (removable(b)) call(b, "onSkillRemoved", p);
            learned.clear();
            hold.putBoolean("done", true);
            sync(p);
            p.displayClientMessage(Component.literal("Your skill tree sleeps in the memory. It wakes when you leave.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
            GroidCinematics.LOG.info("[delve] held {}'s skill tree: {} skills, {} points", p.getGameProfile().getName(), ids.size(), points);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            fail("hold", ex);
        }
    }

    // ------------------------------------------------------------------ restore

    static void restore(ServerPlayer p) {
        CompoundTag hold = persisted(p).getCompound(KEY);
        try {
            Object skills = skills(p);
            if (skills == null) return;                                                                 // the tree mod is gone: keep the hold for when it is back
            @SuppressWarnings("unchecked") List<Object> learned = (List<Object>) skills.getClass().getMethod("getPlayerSkills").invoke(skills);
            Method byId = Class.forName("daripher.skilltree.data.reloader.SkillsReloader").getMethod("getSkillById", ResourceLocation.class);
            int lost = 0;
            List<Object> back = new ArrayList<>();
            for (Tag t : hold.getList("skills", Tag.TAG_STRING)) {
                ResourceLocation id = ResourceLocation.tryParse(t.getAsString());
                Object s = id == null ? null : byId.invoke(null, id);
                if (s == null || (boolean) s.getClass().getMethod("isInvalid").invoke(s)) lost++;   // gone from the tree's data: its point comes back
                else if (!learned.contains(s)) back.add(s);
            }
            for (Object s : learned) for (Object b : bonuses(s)) if (removable(b)) call(b, "onSkillRemoved", p);   // nothing doubled if any slipped in
            learned.addAll(back);
            for (Object s : learned) s.getClass().getMethod("learn", ServerPlayer.class, boolean.class).invoke(s, p, false);   // as the tree does at login
            int now = hold.getBoolean("done") ? (int) skills.getClass().getMethod("getSkillPoints").invoke(skills) : 0;   // a hold cut short may not have zeroed them
            skills.getClass().getMethod("setSkillPoints", int.class).invoke(skills, hold.getInt("points") + now + lost);
            persisted(p).remove(KEY);
            sync(p);
            p.displayClientMessage(Component.literal("Your skill tree wakes.").withStyle(net.minecraft.ChatFormatting.GRAY), true);
            GroidCinematics.LOG.info("[delve] gave back {}'s skill tree: {} skills, {} points ({} gone from the tree, refunded)", p.getGameProfile().getName(),
                    learned.size(), hold.getInt("points") + now + lost, lost);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            if (System.currentTimeMillis() - lastWarn > 60_000) GroidCinematics.LOG.error("[delve] could not give back {}'s skill tree; trying again", p.getGameProfile().getName(), ex);
            lastWarn = System.currentTimeMillis();
        }
    }

    // ------------------------------------------------------------------ Passive Skill Tree, by reflection

    private static Object skills(ServerPlayer p) throws ReflectiveOperationException {
        try {
            Class<?> provider = Class.forName("daripher.skilltree.capability.skill.PlayerSkillsProvider");
            if (!(boolean) provider.getMethod("hasSkills", Player.class).invoke(null, p)) return null;
            return provider.getMethod("get", Player.class).invoke(null, p);
        } catch (ClassNotFoundException none) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object> bonuses(Object skill) throws ReflectiveOperationException {
        return (List<Object>) skill.getClass().getMethod("getBonuses").invoke(skill);
    }

    /** Attribute bonuses only (the rest read the learned list, which is emptied); never a Curios slot bonus, whose removal spills the slot. */
    private static boolean removable(Object bonus) throws ReflectiveOperationException {
        String name = bonus.getClass().getName();
        if (name.endsWith(".AllAttributesBonus")) return true;
        if (!name.endsWith(".AttributeBonus")) return false;
        Object a = bonus.getClass().getMethod("getAttribute").invoke(bonus);
        return a == null || !a.getClass().getName().endsWith("SlotAttribute");
    }

    private static void call(Object bonus, String name, ServerPlayer p) throws ReflectiveOperationException {
        for (Method m : bonus.getClass().getMethods())
            if (m.getName().equals(name) && m.getParameterCount() == 1) {
                m.invoke(bonus, p);
                return;
            }
    }

    private static void sync(ServerPlayer p) throws ReflectiveOperationException {
        Object channel = Class.forName("daripher.skilltree.network.NetworkDispatcher").getField("network_channel").get(null);
        Object msg = Class.forName("daripher.skilltree.network.message.SyncPlayerSkillsMessage").getConstructor(Player.class).newInstance(p);
        channel.getClass().getMethod("send", PacketDistributor.PacketTarget.class, Object.class).invoke(channel, PacketDistributor.PLAYER.with(() -> p), msg);
    }

    private static CompoundTag persisted(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static void fail(String what, Exception ex) {
        broken = true;
        GroidCinematics.LOG.error("[delve] could not {} a skill tree; no more holds until restart", what, ex);
    }
}
