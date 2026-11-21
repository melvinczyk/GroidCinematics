package com.groid.cinematics.boss;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Progression locks between bosses: a gated boss cannot be hurt by players until the bosses it requires have been killed by anyone, ever (one
 * player's kill opens it for the whole server). The gates are the datapack's ({@code groid_bosses} files, {@link BossRoster}); a refused blow is
 * cancelled and the attacker told, on the action bar, what is still outstanding. A boss in a cycle of gates is left open (and the log says so),
 * never made unkillable. Operators force a gate open with {@code /groid bosses gate unlock <boss>} (kept with the world). Only players are held
 * back: fire, lava and other mobs still hurt a gated boss. Ported from the pack's boss_gating.js.
 * <p>
 * A Mythic boss (tier 5) is sealed for good: players can never hurt it, gate or no gate, nor summon it ({@link #summoned}).
 * <p>
 * Also here: Simply Swords' Watcher Claymore executes anything under a quarter of its health with one huge blow; that blow is refused on a boss.
 */
public final class BossGates {
    /** Tier of the Mythic bosses: no player can ever hurt one (fire, lava, other mobs and the bosses' own scripts still do). */
    private static final int MYTHIC = 5;
    private static final Map<UUID, Long> TOLD = new HashMap<>();
    private static Map<String, BossRoster.Gate> checked;
    private static Map<String, BossRoster.Gate> from;

    /** Where and when each player last clicked a block or used an item: a Mythic boss that appears near one soon after is a summon, and is refused. */
    private record Click(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, net.minecraft.world.phys.Vec3 at, long tick) {}
    private static final Map<UUID, Click> CLICKS = new HashMap<>();
    private static final int SUMMON_TICKS = 400;
    private static final double SUMMON_NEAR = 48;
    /** The tick a command last ran in: operators' summons are not refused. */
    private static long commanded = Long.MIN_VALUE;

    private BossGates() {}

    private static void clicked(net.minecraft.world.entity.player.Player p, net.minecraft.world.phys.Vec3 at) {
        if (p instanceof ServerPlayer sp) CLICKS.put(p.getUUID(), new Click(sp.level().dimension(), at, sp.level().getGameTime()));
    }

    @SubscribeEvent
    public static void clickBlock(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        clicked(e.getEntity(), net.minecraft.world.phys.Vec3.atCenterOf(e.getPos()));
    }

    @SubscribeEvent
    public static void clickItem(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem e) {
        clicked(e.getEntity(), e.getEntity().position());
    }

    @SubscribeEvent
    public static void clickEntity(net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) {
        clicked(e.getEntity(), e.getEntity().position());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void command(net.minecraftforge.event.CommandEvent e) {
        commanded = e.getParseResults().getContext().getSource().getServer().getTickCount();
    }

    @SubscribeEvent
    public static void quit(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        CLICKS.remove(e.getEntity().getUUID());
    }

    /** A Mythic boss cannot be summoned by a player (an altar, a summoning item, ...): one that joins the world soon after a player clicked near it never does. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void summoned(net.minecraftforge.event.entity.EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof net.minecraft.server.level.ServerLevel level) || !(e.getEntity() instanceof LivingEntity boss) || e.loadedFromDisk()) return;
        if (BossRoster.tier(boss.getType()) != MYTHIC || level.getServer().getTickCount() == commanded) return;
        long now = level.getGameTime();
        for (var en : CLICKS.entrySet()) {
            Click c = en.getValue();
            if (c.dim != level.dimension() || now - c.tick > SUMMON_TICKS || c.at.distanceToSqr(boss.position()) > SUMMON_NEAR * SUMMON_NEAR) continue;
            e.setCanceled(true);
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(en.getKey());
            if (p != null) p.displayClientMessage(Component.literal(BossRoster.name(BossRoster.id(boss.getType())) + " cannot be summoned by mortals").withStyle(ChatFormatting.DARK_PURPLE), true);
            return;
        }
    }

    /** The gates with every boss caught in a cycle dropped. */
    static Map<String, BossRoster.Gate> gates() {
        Map<String, BossRoster.Gate> all = BossRoster.gates();
        if (all == from) return checked;
        Map<String, BossRoster.Gate> out = new HashMap<>(all);
        for (String id : all.keySet()) if (cycles(all, id, id, new HashSet<>())) {
            out.remove(id);
            GroidCinematics.LOG.warn("[bosses] gate on {} is part of a cycle: left open", id);
        }
        from = all;
        return checked = out;
    }

    private static boolean cycles(Map<String, BossRoster.Gate> all, String start, String at, Set<String> seen) {
        BossRoster.Gate g = all.get(at);
        if (g == null || !seen.add(at)) return false;
        for (String r : g.requires()) if (r.equals(start) || cycles(all, start, r, seen)) return true;
        return false;
    }

    /** Whether anybody has a kill (or the old counter's record) against this boss. */
    public static boolean killed(String id) {
        BossLedger.BossSum b = BossFights.ledger().summary(BossFights.CATALOGUE).bosses().get(id);
        return b != null && b.kills > 0;
    }

    /** The bosses still standing between the players and this one; empty when it is open. */
    public static List<String> outstanding(MinecraftServer s, String id) {
        BossRoster.Gate g = gates().get(id);
        if (g == null || Unlocked.of(s).ids.contains(id)) return List.of();
        List<String> left = new ArrayList<>();
        for (String r : g.requires()) if (!killed(r)) left.add(r);
        if (g.any() && left.size() < g.requires().size()) return List.of();
        return left;
    }

    private static boolean refuse(LivingEntity boss, ServerPlayer p) {
        if (boss.level().isClientSide || !BossRoster.tracked(boss.getType()) || p == null) return false;
        String id = BossRoster.id(boss.getType());
        if (BossRoster.tier(boss.getType()) == MYTHIC) {
            long t = System.currentTimeMillis();
            if (t - TOLD.getOrDefault(p.getUUID(), 0L) > 2000) {
                TOLD.put(p.getUUID(), t);
                p.displayClientMessage(Component.literal(BossRoster.name(id) + " cannot be harmed by mortals").withStyle(ChatFormatting.DARK_PURPLE), true);
            }
            return true;
        }
        List<String> left = outstanding(p.server, id);
        if (left.isEmpty()) return false;
        long now = System.currentTimeMillis();
        if (now - TOLD.getOrDefault(p.getUUID(), 0L) > 2000) {
            TOLD.put(p.getUUID(), now);
            List<String> names = new ArrayList<>();
            for (String r : left) names.add(BossRoster.name(r));
            String list = names.size() <= 3 ? String.join(", ", names) : String.join(", ", names.subList(0, 3)) + " and " + (names.size() - 3) + " more";
            BossRoster.Gate g = gates().get(id);
            p.displayClientMessage(Component.literal(BossRoster.name(id) + " is sealed: defeat " + (g.any() ? "one of " : "") + list + " first").withStyle(ChatFormatting.RED), true);
        }
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent e) {
        if (refuse(e.getEntity(), BossFights.player(e.getSource()))) e.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void swung(AttackEntityEvent e) {
        if (e.getTarget() instanceof LivingEntity l && e.getEntity() instanceof ServerPlayer p && refuse(l, p)) e.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void shot(ProjectileImpactEvent e) {
        if (e.getRayTraceResult() instanceof EntityHitResult r && r.getEntity() instanceof LivingEntity l && refuse(l, BossFights.player(e.getProjectile())))
            e.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
    }

    /** The Watcher Claymore's execute (at least 1000 damage, and ten times the target's health) never lands on a boss. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void execute(LivingHurtEvent e) {
        LivingEntity t = e.getEntity();
        if (t.level().isClientSide || !BossRoster.tracked(t.getType()) || e.getAmount() < 1000 || e.getAmount() < t.getMaxHealth() * 10) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        for (var hand : new net.minecraft.world.item.ItemStack[]{p.getMainHandItem(), p.getOffhandItem()})
            if (BuiltInRegistries.ITEM.getKey(hand.getItem()).toString().equals("simplyswords:watcher_claymore")) {
                e.setCanceled(true);
                return;
            }
    }

    /** Gates forced open by an operator, saved with the world. */
    static final class Unlocked extends SavedData {
        final Set<String> ids = new LinkedHashSet<>();

        static Unlocked of(MinecraftServer s) {
            return s.overworld().getDataStorage().computeIfAbsent(Unlocked::load, Unlocked::new, "groidcinematics_boss_gates");
        }

        static Unlocked load(CompoundTag t) {
            Unlocked u = new Unlocked();
            for (Tag x : t.getList("open", Tag.TAG_STRING)) u.ids.add(x.getAsString());
            return u;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            ListTag l = new ListTag();
            ids.forEach(i -> l.add(StringTag.valueOf(i)));
            t.put("open", l);
            return t;
        }
    }

    static List<String> report(MinecraftServer s) {
        List<String> out = new ArrayList<>();
        for (var g : gates().entrySet()) {
            List<String> left = outstanding(s, g.getKey());
            boolean forced = Unlocked.of(s).ids.contains(g.getKey());
            out.add(BossRoster.name(g.getKey()) + ": " + (forced ? "OPEN (forced)" : left.isEmpty() ? "OPEN" : "sealed, " + left.size() + " to go"));
        }
        return out;
    }

    static boolean force(MinecraftServer s, String id, boolean open) {
        Unlocked u = Unlocked.of(s);
        boolean changed = open ? u.ids.add(id) : u.ids.remove(id);
        if (changed) u.setDirty();
        return changed;
    }
}
