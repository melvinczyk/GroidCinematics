package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * What the Wisp has to say about a fight once it is over (or has gone on too long): a boss down (flawless, close call, or a slog), a close shave survived, and a fight
 * that will not end. A fight is the stretch in which a player hits or is hit by a hostile mob, ended by eight quiet seconds. Every line goes through {@link Wisps#remark}.
 */
public final class WispFights {
    private static final int END = 20 * 8, LONG = 20 * 90;

    private static final class Fight {
        long start, last;
        double taken, minFrac = 1;
        String foe = "";
        double foeHp;
        boolean boss, spokeLong;
    }

    private static final Map<UUID, Fight> FIGHTS = new HashMap<>();
    private record Down(String name, long at) {}
    private static final Map<UUID, Down> LAST = new HashMap<>();                    // player -> the last boss they brought down

    /** The boss this player brought down in the last twenty minutes, or null: what two wisps gossip about. */
    static String lastBoss(UUID id, long now) {
        Down d = LAST.get(id);
        return d != null && now - d.at < 20 * 60 * 20 ? d.name : null;
    }

    private WispFights() {}

    /** Helvar rises into his second (1) or third (2) life. */
    public static void helvarLife(ServerPlayer p, int life) {
        if (life == 1) Wisps.remark(p, 1.0, 5, "He's up again. Watch the banners.", "He cheated death. Again.");
        else Wisps.remark(p, 1.0, 5, "His soul, in his own steel. Careful.", "The Echo. His last life.");
    }

    private static boolean isBoss(LivingEntity e) {
        return WispBosses.bossLike(e);
    }

    private static boolean foe(LivingEntity e) {
        return e instanceof Enemy || e instanceof Mob m && m.getTarget() instanceof Player || isBoss(e);
    }

    private static Fight touch(ServerPlayer p, LivingEntity other) {
        long now = p.serverLevel().getGameTime();
        Fight f = FIGHTS.get(p.getUUID());
        if (f == null || now - f.last > END) {
            f = new Fight();
            f.start = now;
            FIGHTS.put(p.getUUID(), f);
        }
        f.last = now;
        if (other.getMaxHealth() >= f.foeHp) {
            f.foeHp = other.getMaxHealth();
            f.foe = WispMind.nameOf(other.getType());
            f.boss |= isBoss(other);
            WispOpinion.note(p, other.getType());                              // what they are fighting is what "it" is
        }
        return f;
    }

    @SubscribeEvent
    public static void damaged(LivingDamageEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim instanceof ServerPlayer p) {
            if (!(e.getSource().getEntity() instanceof LivingEntity src) || src instanceof Player || !foe(src)) return;
            Fight f = touch(p, src);
            f.taken += e.getAmount();
            f.minFrac = Math.min(f.minFrac, Math.max(0, (p.getHealth() - e.getAmount()) / p.getMaxHealth()));
            if (isBoss(src)) WispBossTalk.hit(p, src);
        } else if (e.getSource().getEntity() instanceof ServerPlayer p && foe(victim)) {
            touch(p, victim);
            if (isBoss(victim)) WispBossTalk.hit(p, victim);
        }
    }

    /** Are they in a fight right now (hit or hit back within the last eight seconds)? */
    static boolean inFight(ServerPlayer p, long now) {
        Fight f = FIGHTS.get(p.getUUID());
        return f != null && now - f.last <= END;
    }

    /** A boss has just died to this player (or they were in the fight). True if it was one, and so is dealt with here. */
    static boolean bossDown(ServerPlayer p, LivingEntity dead) {
        if (!isBoss(dead)) return false;
        Fight f = FIGHTS.get(p.getUUID());
        long now = p.serverLevel().getGameTime();
        String name = WispMind.nameOf(dead.getType());
        LAST.put(p.getUUID(), new Down(name, now));
        WispRecall.event(p, "boss", name);
        WispPlaces.boss(p, name, dead.blockPosition());                                     // where it happened, to remember when they pass by
        WispNews.add(p, "boss", name);
        if (WispBossTalk.death(p, dead)) {
            if (f != null) FIGHTS.remove(p.getUUID());
            WispCare.bossKill(p, name, f == null ? -1 : (now - f.start) / 20, f != null && f.taken < 1);
            return true;
        }
        if (f == null || now - f.last > END) {
            Wisps.remark(p, 0.9, 20, name + " is down. I blinked and missed it.", name + ", gone. Well done.");
            WispCare.bossKill(p, name, -1, false);
            return true;
        }
        long secs = (now - f.start) / 20;
        FIGHTS.remove(p.getUUID());
        if (f.taken < 1) Wisps.remark(p, 1.0, 20, name + " down, and not a scratch on you. Show-off.", "Flawless. " + name + " never touched you. I'd clap.", "Not one hit taken. I'm a little in awe. And a little suspicious.");
        else if (f.minFrac <= 0.25) Wisps.remark(p, 1.0, 20, name + " is down. You had " + Math.max(1, Math.round(f.minFrac * p.getMaxHealth() / 2)) + " heart" + (f.minFrac * p.getMaxHealth() < 3 ? "" : "s") + " left at the worst. I aged a decade.", "That was a hair's breadth. " + name + " down. Please never do that again.", "You won. I thought we'd lost. We won. Breathe.");
        else if (secs >= 120) Wisps.remark(p, 1.0, 20, name + " finally down. " + (secs / 60) + " minutes. My glow went dim waiting.", "That took " + (secs / 60) + " minutes. But it's dead, so: worth it.", "Done. " + name + " is dead, and we have time to talk about how long that took. Later.");
        else Wisps.remark(p, 1.0, 20, name + " falls. Good fight.", name + " is down. Take a breath.", "That's " + name + " dealt with. I'd cheer, if cheering counted.");
        WispCare.bossKill(p, name, secs, f.taken < 1);
        return true;
    }

    /** Every two seconds per player: a fight that has gone quiet, or has not stopped. */
    static void tick(ServerLevel level, ServerPlayer p) {
        Fight f = FIGHTS.get(p.getUUID());
        if (f == null) return;
        long now = level.getGameTime();
        if (now - f.last > END) {
            FIGHTS.remove(p.getUUID());
            if (!f.boss) WispDeeds.fought(p, f.foe, f.foeHp, f.minFrac, f.taken, (now - f.start) / 20);       // a boss is remembered when it falls, not when the scrap ends
            if (p.isAlive() && f.minFrac <= 0.2 && f.taken >= 4 && now - f.start >= 20 * 4)
                Wisps.remark(p, 0.8, 60, "That was close. You were down to " + Math.max(1, Math.round(f.minFrac * p.getMaxHealth() / 2)) + " heart" + (f.minFrac * p.getMaxHealth() < 3 ? "" : "s") + ". Eat something. Sit down.", "Don't ever do that to me again.", "You're still here. Good. I'd like that to continue.");
            return;
        }
        if (!f.spokeLong && now - f.start >= LONG && f.foeHp >= 40) {
            f.spokeLong = true;
            Wisps.remark(p, 0.6, 60, "This is a long one. Back off and heal if you need to; it isn't going anywhere.", "Still at it. Mind your health, not just theirs.", "You've been at " + f.foe + " for a while. Pace yourself.");
        }
    }
}
