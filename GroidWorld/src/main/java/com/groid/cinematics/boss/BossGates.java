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
 * Also here: Simply Swords' Watcher Claymore executes anything under a quarter of its health with one huge blow; that blow is refused on a boss.
 */
public final class BossGates {
    private static final Map<UUID, Long> TOLD = new HashMap<>();
    private static Map<String, BossRoster.Gate> checked;
    private static Map<String, BossRoster.Gate> from;

    private BossGates() {}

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
