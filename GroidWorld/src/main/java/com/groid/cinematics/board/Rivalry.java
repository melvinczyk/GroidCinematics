package com.groid.cinematics.board;

import com.groid.cine.scene.SceneManager;
import com.groid.cinematics.boss.BossFights;
import com.groid.cinematics.boss.BossLedger;
import com.groid.cinematics.boss.BossRoster;
import com.groid.cinematics.boss.BossRules;
import com.groid.cinematics.boss.Fight;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * What makes the standings a race (docs/BOSS_FIGHTS.md): after each kill, a new record (a title for its setter, the projectors flash gold, a
 * red toast for whoever lost it, kept for them if offline), first blood, players passing each other and a new champion; during a solo fight,
 * how the fighter stands against the record at a quarter, half and three quarters of the boss's health; and a line on login. The record's
 * own chat line is {@link SoloBoard}'s. Titles and toasts wait until the player's cutscenes are over.
 */
public final class Rivalry {
    private static final String TAG = "[Champions] ";
    private static final int TOP = 10, DELAY = 100, AFTER_SCENE = 40;
    private static final float[] MARKS = {.25f, .5f, .75f};
    private static final Map<Fight, Integer> PACE = new WeakHashMap<>();
    private static final List<Later> LATER = new ArrayList<>();

    private record Later(UUID id, Consumer<ServerPlayer> act, long[] ready) {}

    private Rivalry() {}

    // ------------------------------------------------------------------ after a kill

    /** {@code f} was just added to the ledger; {@code before} is the summary from before it. */
    public static void after(MinecraftServer s, Fight f, BossLedger.Summary before) {
        BossLedger l = BossFights.ledger();
        BossLedger.Summary now = l.summary(BossFights.CATALOGUE);
        BoardFeed feed = BoardFeed.of(s);
        long at = System.currentTimeMillis(), tick = s.getTickCount();
        String bn = BossRoster.name(f.boss);
        BossLedger.BossSum was = before.bosses().get(f.boss), is = now.bosses().get(f.boss);
        if ((was == null || was.kills == 0) && is != null && is.kills > 0 && !is.pioneers.isEmpty()) {     // first blood
            UUID p = is.pioneers.get(0);
            feed.add(new BoardFeed.Event(BoardFeed.FIRST, l.name(p), p, f.boss, -1, "", -1, at));
            String names = String.join(", ", is.pioneers.stream().map(l::name).toList());
            s.getPlayerList().broadcastSystemMessage(tag().append(Component.literal("FIRST BLOOD ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
                    .append(Component.literal(names + (is.pioneers.size() == 1 ? " is" : " are") + " the first ever to kill " + bn).withStyle(ChatFormatting.WHITE)), false);
        }
        UUID oldId = holder(was), newId = holder(is);
        if (newId != null && (oldId == null || !oldId.equals(newId) || time(is, newId) < time(was, oldId))) {      // a new record
            long ms = time(is, newId);
            boolean taken = oldId != null && !oldId.equals(newId);
            String from = taken ? l.name(oldId) : "";
            BoardFeed.Event e = new BoardFeed.Event(BoardFeed.RECORD, l.name(newId), newId, f.boss, ms, from, oldId == null ? -1 : time(was, oldId), at);
            feed.add(e);
            int pts = BossRoster.tier(f.boss) >= 0 ? BossRules.WEIGHT[BossRoster.tier(f.boss)] : 0;
            later(newId, tick, p -> {
                title(p, Component.literal("NEW RECORD").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                        Component.literal(bn + " · " + SoloBoard.time(ms) + (taken && pts > 0 ? "  +" + pts : "")).withStyle(ChatFormatting.WHITE));
                p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.6F, 1.1F);
            });
            for (ServerPlayer p : s.getPlayerList().getPlayers()) CineNetwork.send(p, new CineNetwork.BoardNote(CineNetwork.BoardNote.FLASH, "", "", ""));
            if (taken) {
                ServerPlayer lost = s.getPlayerList().getPlayer(oldId);
                if (lost != null) later(oldId, tick, p -> fell(p, e));
                else feed.lostWhileAway(oldId, e);
            }
        }
        ranks(s, f, before, now);
    }

    /** Fighters who passed someone, and a new champion. */
    private static void ranks(MinecraftServer s, Fight f, BossLedger.Summary before, BossLedger.Summary now) {
        BossLedger.PlayerSum oldTop = top(before), newTop = top(now);
        if (newTop != null && (oldTop == null || !oldTop.id.equals(newTop.id))) {
            BoardFeed.of(s).add(new BoardFeed.Event(BoardFeed.CHAMPION, newTop.name, newTop.id, "", -1, oldTop == null ? "" : oldTop.name, -1, System.currentTimeMillis()));
            s.getPlayerList().broadcastSystemMessage(tag().append(Component.literal("♛ NEW CHAMPION ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                    .append(Component.literal(newTop.name + (oldTop == null ? " is the first champion" : " takes the crown from " + oldTop.name)).withStyle(ChatFormatting.WHITE)), false);
            String crowned = newTop.name, sub = oldTop == null ? "the first champion" : "took the crown from " + oldTop.name;
            for (ServerPlayer p : s.getPlayerList().getPlayers()) later(p.getUUID(), s.getTickCount(), q -> {
                title(q, Component.literal("♛ " + crowned).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), Component.literal(sub).withStyle(ChatFormatting.WHITE));
                q.playNotifySound(SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.5F, 1.2F);
            });
            return;                                                                                     // the crown says it all
        }
        for (Fight.Hit h : BossRules.fighters(f)) {
            BossLedger.PlayerSum a = before.players().get(h.id), b = now.players().get(h.id);
            if (b == null || b.score <= 0 || b.rank > TOP) continue;
            int was = a == null || a.score <= 0 ? Integer.MAX_VALUE : a.rank;
            if (b.rank >= was) continue;
            String passed = b.rank < now.ranked().size() ? now.ranked().get(b.rank).name : null;        // the one now just under them
            s.getPlayerList().broadcastSystemMessage(tag().append(Component.literal(b.name + " moves up to ").withStyle(ChatFormatting.WHITE))
                    .append(Component.literal("#" + b.rank).withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(passed != null && was != Integer.MAX_VALUE ? " (passed " + passed + ")" : "").withStyle(ChatFormatting.GRAY)), false);
            if (b.rank == 2 && newTop != null)
                s.getPlayerList().broadcastSystemMessage(tag().append(Component.literal(b.name + " is " + (newTop.score - b.score) + " points from the crown")
                        .withStyle(ChatFormatting.GRAY)), false);
        }
    }

    private static void fell(ServerPlayer p, BoardFeed.Event e) {
        int tier = BossRoster.tier(e.boss()), pts = tier >= 0 ? BossRules.WEIGHT[tier] : 0;
        CineNetwork.send(p, new CineNetwork.BoardNote(CineNetwork.BoardNote.FELL, "YOUR RECORD FELL",
                e.who() + " took " + BossRoster.name(e.boss()) + (pts > 0 ? " · -" + pts : ""), e.boss()));
        p.playNotifySound(SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.3F, 1.6F);
    }

    // ------------------------------------------------------------------ during a fight

    /** Once a second for each live fight: a solo fighter passing a quarter of the boss's health hears how they stand against the record. */
    public static void pace(MinecraftServer s, LivingEntity boss, Fight f) {
        if (f.hits.size() != 1 || boss.getMaxHealth() <= 0) return;
        long record = SoloBoard.record(f.boss);
        if (record <= 0) return;
        float done = 1 - boss.getHealth() / boss.getMaxHealth();
        int seen = PACE.getOrDefault(f, 0), mark = seen;
        while (mark < MARKS.length && done >= MARKS[mark]) mark++;
        if (mark == seen) return;
        PACE.put(f, mark);
        ServerPlayer p = s.getPlayerList().getPlayer(f.hits.get(0).id);
        if (p == null || SceneManager.watching(p)) return;
        long took = System.currentTimeMillis() - f.start, due = (long) (record * MARKS[mark - 1]), d = took - due;
        String holder = SoloBoard.recordHolder(f.boss);
        boolean ahead = d < 0;
        CineNetwork.send(p, new CineNetwork.BoardNote(ahead ? CineNetwork.BoardNote.PACE : CineNetwork.BoardNote.BEHIND, ahead ? "RECORD PACE" : "BEHIND THE RECORD",
                BossRoster.name(f.boss) + " at " + Math.round(MARKS[mark - 1] * 100) + "% · " + clock(Math.abs(d)) + (ahead ? " ahead of " : " behind ")
                        + (holder == null ? "the record" : holder), f.boss));
    }

    // ------------------------------------------------------------------ on login

    public static void login(ServerPlayer p) {
        BossLedger.Summary sum = BossFights.ledger().summary(BossFights.CATALOGUE);
        BossLedger.PlayerSum me = sum.players().get(p.getUUID());
        List<BoardFeed.Event> lost = BoardFeed.of(p.server).takeLost(p.getUUID());
        if (me != null && me.score > 0) {
            MutableComponent line = tag().append(Component.literal("You are ").withStyle(ChatFormatting.GRAY)).append(Component.literal("#" + me.rank).withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(" with " + me.score + " points").withStyle(ChatFormatting.GRAY));
            if (me.rank > 1) {
                BossLedger.PlayerSum above = sum.ranked().get(me.rank - 2);
                line.append(Component.literal(", " + (above.score - me.score) + " behind " + above.name).withStyle(ChatFormatting.GRAY));
            } else line.append(Component.literal(". You hold the crown.").withStyle(ChatFormatting.GOLD));
            p.sendSystemMessage(line);
        }
        if (!lost.isEmpty()) {
            List<String> what = lost.stream().map(e -> BossRoster.name(e.boss()) + " (" + e.who() + ")").toList();
            p.sendSystemMessage(tag().append(Component.literal("While you were away you lost: ").withStyle(ChatFormatting.RED))
                    .append(Component.literal(String.join(", ", what)).withStyle(ChatFormatting.WHITE)));
            later(p.getUUID(), p.server.getTickCount(), q -> fell(q, lost.get(lost.size() - 1)));
        }
    }

    // ------------------------------------------------------------------ held until the player's scenes are over

    private static void later(UUID id, long tick, Consumer<ServerPlayer> act) {
        LATER.add(new Later(id, act, new long[]{tick + DELAY}));
    }

    public static void tick(MinecraftServer s) {
        long now = s.getTickCount();
        for (Iterator<Later> it = LATER.iterator(); it.hasNext(); ) {
            Later r = it.next();
            ServerPlayer p = s.getPlayerList().getPlayer(r.id());
            if (p == null) { it.remove(); continue; }
            if (SceneManager.watching(p)) r.ready()[0] = Math.max(r.ready()[0], now + AFTER_SCENE);
            else if (now >= r.ready()[0]) {
                r.act().accept(p);
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private static MutableComponent tag() {
        return Component.literal(TAG).withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    private static void title(ServerPlayer p, Component title, Component sub) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        p.connection.send(new ClientboundSetSubtitleTextPacket(sub));
        p.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    /** The record holder of {@code b}: its fastest timed solo, or null. */
    private static UUID holder(BossLedger.BossSum b) {
        if (b == null) return null;
        List<UUID> s = b.soloists();
        return s.isEmpty() || b.players.get(s.get(0)).solo == Long.MAX_VALUE ? null : s.get(0);
    }

    private static long time(BossLedger.BossSum b, UUID id) {
        return b == null || id == null ? Long.MAX_VALUE : b.players.get(id).solo;
    }

    private static BossLedger.PlayerSum top(BossLedger.Summary s) {
        return s.ranked().isEmpty() || s.ranked().get(0).score <= 0 ? null : s.ranked().get(0);
    }

    private static String clock(long ms) {
        return ms / 60000 + ":" + String.format("%02d", ms / 1000 % 60);
    }
}
