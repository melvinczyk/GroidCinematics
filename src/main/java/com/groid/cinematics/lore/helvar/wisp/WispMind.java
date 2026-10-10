package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.army.Camps;
import com.groid.cinematics.lore.helvar.army.Fetching;
import com.groid.cinematics.lore.helvar.army.HostDirector;
import com.groid.cinematics.lore.helvar.army.SoulRiders;
import com.groid.cinematics.lore.helvar.army.Units;
import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;
import com.groid.cinematics.lore.helvar.wisp.WispTalk.Parse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Set;
import java.util.HashSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ServerLevelData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * What the Wisp does with what it is told: {@link WispTalk} says what the player meant, this looks the answer up in the world. There is no model
 * and nothing is sent anywhere: it is a table of things it knows (their grave and bed, the time and weather, villages and other places a few hundred
 * blocks off, unlooted chests and spawners near them, what threatens them, what they are holding, and Helvar's army), each answered from the game itself, in
 * a few short lines for its bubble. It remembers the last thing it was asked ("more" goes deeper), guesses at what a mumble was meant to be, and gives a
 * player who talks to it an answer even if it was not out: calling it by name brings it.
 *
 * <p>{@link #hear} is the one way in: chat feeds it when the Wisp is named or listening, {@code /wisp ask} does too, and a speech-to-text service would
 * only have to hand it the words it heard.
 */
public final class WispMind {
    private static final class Memory {
        Intent last = Intent.UNKNOWN;
        String slot = "";
        int stage, lost;
        long at;
        boolean fresh;
    }

    private static final Map<UUID, Memory> MEM = new HashMap<>();
    private static final String LOOKED = "GroidWispLookAt";
    private static final String[] GONE = {"Fine. Urgent things only.", "Rude. Quiet it is.", "Mm. Only when it matters, then.", "Understood. I'll be over there. Glowing.", "Okay, okay. Only emergencies."};
    private static final String[] NEVER = {"Understood. Say my name if you change your mind.", "Gone for good. Call me if you miss me.", "Alright. I won't come unless you call."};
    private static final String[] BYE = {"See you.", "I'll be around.", "Stay unwritten.", "Bye for now."};

    private WispMind() {}

    /** The player said {@code text} to the Wisp. {@code named}: they used its name (so it comes if it was not here, even if it had been turned off). */
    public static void hear(ServerPlayer p, String text, boolean named) {
        if (!CineConfig.WISP.get() || p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) return;
        Wisps.Mood mood = Wisps.mood(p);
        if (mood == Wisps.Mood.OFF && !named) return;
        Memory m = MEM.computeIfAbsent(p.getUUID(), k -> new Memory());
        long now = level.getGameTime();
        if (now - m.at < 15) return;
        m.at = now;
        Parse parse = WispTalk.parse(text);
        // shouted ("WISP!!!", "HELP!!"): they are in trouble, whatever else it sounded like
        if (WispTalk.shouted(text) && (parse.intent() == Intent.HELLO || parse.intent() == Intent.HELP || parse.intent() == Intent.UNKNOWN || parse.intent() == Intent.THREATS
                || parse.intent() == Intent.STATS)) parse = new Parse(Intent.ALERT, "", 3, null);
        Intent in = parse.intent();

        if (in == Intent.GO_AWAY || in == Intent.NEVER || in == Intent.GOODBYE) {             // they want it gone: it goes, and is not raised just to say so
            Wisp w = Wisps.existing(level, p);
            if (in == Intent.GO_AWAY) Wisps.setMood(p, Wisps.Mood.QUIET);
            if (in == Intent.NEVER) Wisps.setMood(p, Wisps.Mood.OFF);
            String[] lines = in == Intent.GOODBYE ? BYE : in == Intent.NEVER ? NEVER : GONE;
            if (w != null) w.dismiss(lines[level.random.nextInt(lines.length)]);
            else p.displayClientMessage(Component.literal(in == Intent.GOODBYE ? "Your Wisp waves." : in == Intent.NEVER ? "Your Wisp won't come again until you call it by name." : "Your Wisp will only come for something urgent.").withStyle(ChatFormatting.AQUA), true);
            return;
        }

        if (mood == Wisps.Mood.OFF) Wisps.setMood(p, Wisps.Mood.NORMAL);
        m.fresh = Wisps.existing(level, p) == null;
        Wisp w = Wisps.attend(p);
        if (w == null) return;
        String extra = Wisps.engage(w, p, true);
        List<String> out = answer(level, p, w, parse, m, text);
        m.last = in;
        m.slot = parse.slot();
        if (out == null) out = new ArrayList<>();
        if (out.size() > 2) out = new ArrayList<>(out.subList(0, 2));
        if (extra != null) out.add(extra);
        if (!out.isEmpty()) w.reply(out);
    }

    private static List<String> L(String... s) {
        return new ArrayList<>(List.of(s));
    }

    private static List<String> answer(ServerLevel level, ServerPlayer p, Wisp w, Parse parse, Memory m, String text) {
        Wisps.Mood mood = Wisps.mood(p);
        if (parse.intent() != Intent.MORE && parse.intent() != Intent.UNKNOWN) m.stage = 0;
        if (parse.intent() != Intent.UNKNOWN) m.lost = 0;
        switch (parse.intent()) {
            case HELLO:
                if (WispTalk.tokens(text).isEmpty()) return L("Yes?");
                return L(mood == Wisps.Mood.FOND ? "Hello, you! Ask me anything. Well, not anything." : "Hello. Ask me things: 'wisp, help'.");
            case ALERT:
                return WispGifts.aid(level, p, w);
            case STATS:
                return stats(level, p);
            case WHEREAMI:
                return whereAmI(level, p);
            case TALLY:
                return tally(p, parse.slot());
            case COME:
                return L(m.fresh ? (mood == Wisps.Mood.FOND ? "Here! Missed me?" : "Here.") : "I'm right here.");
            case SORRY:
                return L(m.fresh ? "It's fine. I'm back." : "It's fine. I don't hold grudges. Just ledgers, no wait, I don't.");
            case INSULT:
                return L(new String[]{"Ouch. I'm a light, not a doormat.", "Noted. Filed under 'things I'll bring up later'.", "I'm choosing to hear that as affection."}[w.getRandom().nextInt(3)]);
            case STATUS:
                return L(mood == Wisps.Mood.FOND ? "I like it here. I stay longer and visit more." : mood == Wisps.Mood.QUIET ? "Quiet. Only urgent things. Tell me 'come back' if that changes." : "Normal. I warn you, drop by now and then, and don't overstay.");
            case GIFT:
                return WispGifts.give(level, p, w, WispGifts.Gift.valueOf(parse.slot().toUpperCase()));
            case FETCH:
                return fetch(level, p, w, text);
            case WHATISTHAT:
                return whatIsThat(level, p);
            case PING:
                return ping(level, p);
            case MOBCHECK:
                return mobCheck(level, p, text);
            case THANKS:
                return L(w.getRandom().nextBoolean() ? "Any time." : "Don't mention it. Really. He might be listening.");
            case STAY:
                w.stay(20 * 180);
                return L("Alright. I'll hang about for a few minutes.");
            case CHATTY:
                Wisps.setMood(p, Wisps.Mood.FOND);
                w.setChatty(3);
                return L("Oh, good. I'll stay longer and come by more. Say 'quiet' if it's too much.");
            case HEAT:
                Wisps.readout(w, p);
                return null;
            case GRAVE:
                return grave(level, p);
            case HOME:
                return home(level, p);
            case LOCATE:
                return locate(level, p, parse.slot());
            case THREATS:
                return threats(level, p);
            case TIME:
                return time(level);
            case WEATHER:
                return weather(level);
            case HELP:
                return L("Say 'wisp' then: come back, leave, fetch that, what is that, is there a creeper near me, where's a village.",
                        "Favours (they recharge): make me glow, light the way, heal me, slow fall, water breathing, speed.");
            case JOKE:
                return L(Wisps.IDLE[w.getRandom().nextInt(Wisps.IDLE.length)]);
            case WHO:
                return L("A wisp. A small light, and not in his ledger.", "A soul he never wrote down, I think. I'd like to keep it that way.");
            case HOWRU:
                return L(w.getRandom().nextBoolean() ? "Glowing, thanks. You?" : "Can't complain. I'm a light; the bar is low.");
            case MORE:
                return more(level, p, m);
            case LORE:
                return lore(level, p, parse.slot(), 0);
            default:
                return unknown(parse, m);
        }
    }

    // ---------------------------------------------------------------- what it knows of the world

    private static String ago(long ticks) {
        long m = Math.round(ticks / 1200.0);
        return m < 1 ? "less than a minute ago" : m == 1 ? "about a minute ago" : m < 120 ? m + " minutes ago" : Math.round(m / 60.0) + " hours ago";
    }

    /** Where, when and to what they last died, and how long their things will last on the ground. */
    private static List<String> grave(ServerLevel level, ServerPlayer p) {
        Wisps.Grave g = Wisps.grave(p);
        if (g == null) return L("No grave that I know of. You haven't died since I've been watching.");
        long since = Math.max(0, level.getServer().overworld().getGameTime() - g.time());
        String cause = g.cause().isEmpty() ? "something" : g.cause();
        String where = Wisps.where(p, g.dim(), g.at());
        List<String> out = L("You died to " + cause + " " + ago(since) + ".");
        String vertical = "";
        if (p.level().dimension() == g.dim()) {
            int dy = g.at().getY() - p.getBlockY();
            vertical = dy < -4 ? ", " + -dy + " below you" : dy > 4 ? ", " + dy + " above you" : "";
        }
        String coords = " (" + g.at().getX() + ", " + g.at().getY() + ", " + g.at().getZ() + ")";
        String things = where == null ? "Your things are right here" + vertical + coords + "." : "Your things are " + where + vertical + coords + ".";
        if (since < 6000) things += " They vanish in about " + Math.max(1, Math.round((6000 - since) / 1200.0)) + " minutes.";
        else things += " Anything left will have gone.";
        out.add(things);
        return out;
    }

    private static List<String> home(ServerLevel level, ServerPlayer p) {
        BlockPos at = p.getRespawnPosition();
        ResourceKey<Level> dim = p.getRespawnDimension();
        if (at == null) {
            at = level.getServer().overworld().getSharedSpawnPos();
            dim = Level.OVERWORLD;
            String where = Wisps.where(p, dim, at);
            return L("You've no bed or anchor set. Death would send you to the world's spawn, " + (where == null ? "right here." : where + "."));
        }
        String where = Wisps.where(p, dim, at);
        return L(where == null ? "Your bed is close. You're nearly home." : "Your bed is " + where + ".");
    }

    private record Place(String name, boolean nether) {}

    private static final Map<String, Place> PLACES = Map.of(
            "village", new Place("A village", false), "ruined_portal", new Place("A ruined portal", false), "pillager_outpost", new Place("A pillager outpost", false),
            "woodland_mansion", new Place("A woodland mansion", false), "ocean_monument", new Place("An ocean monument", false), "ancient_city", new Place("An ancient city", false),
            "fortress", new Place("A Nether fortress", true), "bastion_remnant", new Place("A bastion", true));

    /** The nearest of a kind of place, a few hundred blocks off at most: a direction and a distance, never coordinates. Rationed: looking far is work. */
    private static List<String> locate(ServerLevel level, ServerPlayer p, String id) {
        Place s = PLACES.get(id);
        if (s == null) return L("I don't know that kind of place.");
        boolean nether = level.dimension() == Level.NETHER;
        if (!nether && level.dimension() != Level.OVERWORLD) return L("I can't feel places from here.");
        if (s.nether() != nether) return L(nether ? "That's an Overworld thing. Not in here." : "That's Nether business. Down there, not up here.");
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        if (now < d.getLong(LOOKED)) return L("Give me a moment. Looking far makes me flicker.");
        d.putLong(LOOKED, now + 20 * 45);
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var holder = reg.getHolder(ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("minecraft", id)));
        if (holder.isEmpty()) return L("I can't feel any of those in this world.");
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder.get()), p.blockPosition(), 48, false);
        if (found == null) return L("Nothing of the kind within a long walk. Try somewhere else.");
        BlockPos at = found.getFirst();
        double dist = Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ());
        if (dist < 40) return L(s.name() + ", right near you. Look about.");
        return L(s.name() + ", about " + Math.round(dist / 10) * 10 + " blocks " + Wisps.compass(p, at.getX(), at.getZ()) + ".");
    }

    private static List<String> threats(ServerLevel level, ServerPlayer p) {
        List<String> out = new ArrayList<>();
        Mob rider = SoulRiders.active(level, p);
        if (rider != null) out.add("A Soul Rider is hunting you, " + Math.round(rider.distanceTo(p) / 10) * 10 + " blocks " + Wisps.compass(p, rider.getX(), rider.getZ()) + ".");
        var host = HostDirector.active(level.getServer(), p);
        if (host != null) {
            double d = Math.hypot(host.x - p.getX(), host.z - p.getZ());
            out.add(host.materialized ? "His host is on the field, " + Math.round(d / 10) * 10 + " blocks off." : "His host is marching, " + Math.round(d / 10) * 10 + " blocks " + Wisps.compass(p, host.x, host.z) + ".");
        }
        if (Fetching.active(level.getServer())) out.add("The Fetching is on: hounds are loose. Put walls round you.");
        if (Camps.near(level, p.blockPosition(), 160)) out.add("One of his camps is within 160 blocks.");
        int units = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(40), e -> e.isAlive() && e.getPersistentData().contains(Units.KIND)).size();
        if (units > 0) out.add(units + " of his within 40 blocks.");
        int h = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24), e -> e instanceof Enemy && e.isAlive() && !e.getPersistentData().contains(Units.KIND)).size();
        if (h > 0) out.add(h + " hostile thing" + (h == 1 ? "" : "s") + " within 24 blocks.");
        if (out.isEmpty()) out.add("Nothing I can feel. For now.");
        return out;
    }

    private static String minutes(long ticks) {
        long m = Math.round(ticks / 1200.0);
        return m < 1 ? "under a minute" : m == 1 ? "about a minute" : "about " + m + " minutes";
    }

    private static List<String> time(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) return L("No sun in here. Time is a rumour.");
        long t = level.getDayTime() % 24000;
        List<String> out = new ArrayList<>();
        if (t < 13000) out.add("Dusk in " + minutes(13000 - t) + ".");
        else if (t < 23000) out.add("It's night. Dawn in " + minutes(23000 - t) + ".");
        else out.add("Dawn's here. The dead are going.");
        if (Fetching.active(level.getServer())) out.add("And the hounds are out. Stay in.");
        return out;
    }

    private static List<String> weather(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) return L("No weather in here, only moods.");
        if (!(level.getLevelData() instanceof ServerLevelData d)) return L(level.isRaining() ? "It's raining." : "It's clear.");
        if (level.isThundering()) return L("Thunder, right now. " + minutes(d.getThunderTime()) + " more of it.");
        if (level.isRaining()) return L("It's raining. It clears in " + minutes(d.getRainTime()) + ".");
        long t = d.getRainTime();
        return L(t > 20 * 60 * 40 ? "Clear skies for a good long while." : "Clear now. Rain in " + minutes(t) + ", I think.");
    }

    private static String compassWord(float yaw) {
        String[] w = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};
        return w[Math.floorMod(Math.round(yaw / 45F), 8)];
    }

    /** How they are: health, food, what is wrong with them, what is on them. */
    static List<String> stats(ServerLevel level, ServerPlayer p) {
        int hp = Math.round(p.getHealth()), max = Math.round(p.getMaxHealth()), food = p.getFoodData().getFoodLevel();
        List<String> out = new ArrayList<>();
        String h = hp >= max - 1 ? "healthy" : hp * 2 >= max ? "a bit hurt" : "badly hurt";
        out.add("You're " + h + ": " + hp + "/" + max + " health, " + (food >= 18 ? "well fed" : food >= 10 ? "peckish" : food >= 6 ? "hungry" : "starving") + ".");
        List<String> bad = new ArrayList<>();
        for (MobEffectInstance e : p.getActiveEffects()) if (!e.getEffect().isBeneficial()) bad.add(e.getEffect().getDisplayName().getString().toLowerCase());
        if (p.isOnFire()) bad.add("on fire");
        long hunters = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20), m -> m instanceof Enemy && m.isAlive() && m.getTarget() == p).size();
        if (!bad.isEmpty()) out.add("Afflicted: " + String.join(", ", bad) + (hunters > 0 ? "; " + hunters + " on you." : "."));
        else if (hunters > 0) out.add(hunters + " thing" + (hunters == 1 ? " is" : "s are") + " after you.");
        return out;
    }

    private static List<String> whereAmI(ServerLevel level, ServerPlayer p) {
        String dim = level.dimension() == Level.NETHER ? "the Nether" : level.dimension() == Level.END ? "the End" : level.dimension() == Level.OVERWORLD ? "the Overworld" : level.dimension().location().getPath();
        var key = level.getBiome(p.blockPosition()).unwrapKey();
        String biome = "somewhere";
        if (key.isPresent()) {
            StringBuilder b = new StringBuilder();
            for (String w : key.get().location().getPath().split("_")) b.append(b.length() > 0 ? " " : "").append(w.isEmpty() ? w : Character.toUpperCase(w.charAt(0)) + w.substring(1));
            biome = b.toString();
        }
        List<String> out = L("You're in " + dim + ", in a " + biome + ", at y " + p.getBlockY() + ", facing " + compassWord(p.getYRot()) + ".");
        BlockPos home = p.getRespawnPosition();
        if (home != null && p.getRespawnDimension() == level.dimension()) {
            String w = Wisps.where(p, level.dimension(), home);
            out.add(w == null ? "Home is close." : "Your bed is " + w + ".");
        }
        return out;
    }

    private static List<String> tally(ServerPlayer p, String what) {
        var stats = p.getStats();
        switch (what) {
            case "deaths" -> {
                int n = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DEATHS));
                return L(n == 0 ? "You haven't died. Not once. Suspicious." : "You've died " + n + " time" + (n == 1 ? "" : "s") + ". I've been counting. I'm not judging. Much.");
            }
            case "kills" -> {
                int n = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.MOB_KILLS));
                return L("You've killed " + n + " thing" + (n == 1 ? "" : "s") + ". The ledger isn't pleased, or maybe it is.");
            }
            default -> {
                long ticks = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME));
                long h = ticks / 72000, m = (ticks / 1200) % 60;
                return L("You've played about " + h + " hour" + (h == 1 ? "" : "s") + " and " + m + " minutes. Go outside. Well. Further outside.");
            }
        }
    }

    // ---------------------------------------------------------------- doing things for them

    private static final Set<String> FETCH_STOP = Set.of("fetch", "grab", "bring", "pick", "up", "collect", "retrieve", "that", "this", "it", "my", "the", "get", "me", "go", "item", "thing", "stuff",
            "drop", "dropped", "there", "over", "a", "an", "some", "to", "for", "please", "from", "ground", "floor", "here", "help", "can", "you", "could", "while", "keep", "all", "of", "gather", "and",
            "them", "everything", "chest", "barrel", "box", "storage", "crate", "i", "need", "want", "would", "just", "also", "out", "in", "off", "on", "wisp", "still", "more", "again");

    /**
     * Gets things for them, slowly and not far: a dropped item or one out of storage of theirs ("get my sword", "grab my cabbage" out of a barrel), or, for
     * "pick up gem dust for a while", everything that matches off the ground for 45 seconds. A name is matched against the registry and display names
     * ({@link WispItems}), so it works for any modded item. It will not touch storage that is not theirs or has not been looted.
     */
    private static List<String> fetch(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        if (w.busy()) return L("One thing at a time.");
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        List<String> all = WispTalk.tokens(text);
        boolean gather = false;
        for (String t : all) gather |= t.equals("while") || t.equals("keep") || t.equals("gather") || t.equals("everything") || t.equals("all");
        if (now < d.getLong(gather ? "GroidWispGather" : "GroidWispFetch")) return L(gather ? "I need a rest first. Ask me again in a few minutes." : "Catching my breath. Give me a moment.");
        List<String> q = new ArrayList<>();
        for (String t : all) if (t.length() >= 2 && !FETCH_STOP.contains(t)) q.add(t);

        List<ItemEntity> ground = new ArrayList<>(level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(Wisp.REACH), it -> it.isAlive() && it.tickCount > 5 && !it.getItem().isEmpty()));
        if (q.isEmpty()) {                                                  // "that": the one they are facing, else the nearest
            if (ground.isEmpty()) return L("Nothing on the ground within " + Wisp.REACH + " blocks.");
            Vec3 look = p.getLookAngle(), eye = p.getEyePosition();
            ItemEntity best = null;
            double bestScore = -2;
            for (ItemEntity it : ground) {
                Vec3 to = it.position().subtract(eye);
                double dist = Math.max(1, to.length()), score = (look.dot(to.scale(1 / dist)) > 0.93 ? 1 : 0) - dist / 100.0;
                if (score > bestScore) {
                    bestScore = score;
                    best = it;
                }
            }
            d.putLong("GroidWispFetch", now + 20 * 20);
            w.fetch(best);
            return L("On it. Slowly.");
        }

        var want = WispItems.matcher(q);
        String named = String.join(" ", q);
        if (gather) {
            boolean any = false;
            for (ItemEntity it : ground) any |= want.test(it.getItem());
            if (!any) return L("I don't see any " + named + " on the ground near you.");
            d.putLong("GroidWispGather", now + 20 * 240);
            w.gather(want, 20 * 45, 40);
            return L("Alright. I'll bring you " + named + " for about a minute. I'm not fast.");
        }

        // one trip: from the ground or from their own storage, whichever has it; if several things answer to the name, the closest match, or it asks
        java.util.Map<net.minecraft.world.item.Item, double[]> seen = new java.util.HashMap<>();          // item -> {where: 0 ground / 1 chest, distance}
        java.util.Map<net.minecraft.world.item.Item, ItemEntity> onGround = new java.util.HashMap<>();
        for (ItemEntity it : ground)
            if (want.test(it.getItem())) {
                double dist = it.distanceToSqr(p);
                var cur = seen.get(it.getItem().getItem());
                if (cur == null || dist < cur[1]) {
                    seen.put(it.getItem().getItem(), new double[]{0, dist});
                    onGround.put(it.getItem().getItem(), it);
                }
            }
        var stored = WispItems.inStorage(WispItems.owned(level, p, Wisp.REACH), p, want);
        for (var e : stored.entrySet()) seen.putIfAbsent(e.getKey(), new double[]{1, e.getValue().distSqr(p.blockPosition())});
        if (seen.isEmpty()) return L("I can't find any " + named + " on the ground or in your chests nearby.");
        int best = Integer.MAX_VALUE;
        List<net.minecraft.world.item.Item> top = new ArrayList<>();
        for (var item : seen.keySet()) {
            int x = WispItems.extra(item, q);
            if (x < best) {
                best = x;
                top.clear();
            }
            if (x == best) top.add(item);
        }
        if (top.size() > 1) {
            top.sort((a, b) -> WispItems.name(a).compareTo(WispItems.name(b)));
            List<String> names = new ArrayList<>();
            for (var item : top.subList(0, Math.min(3, top.size()))) names.add(WispItems.name(item));
            return L("Which one? I see " + String.join(", ", names) + (top.size() > 3 ? " and more" : "") + ".", "Say which, and I'll get it.");
        }
        var item = top.get(0);
        d.putLong("GroidWispFetch", now + 20 * 20);
        if (seen.get(item)[0] == 0) {
            w.fetch(onGround.get(item));
            return L("On it. Slowly.");
        }
        w.fetchFrom(stored.get(item), s -> s.getItem() == item, 16);
        return L("Getting the " + WispItems.name(item).toLowerCase() + " from your storage. Slowly.");
    }

    private static Entity lookedAt(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(range));
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, end, p.getBoundingBox().expandTowards(p.getLookAngle().scale(range)).inflate(1.0),
                e -> !e.isSpectator() && e.isPickable() && !(e instanceof Wisp));
        return hit == null ? null : hit.getEntity();
    }

    /** A mob's name; the translation may be missing on a server, then it is made out of the registry name. */
    static String nameOf(EntityType<?> t) {
        String s = t.getDescription().getString();
        if (s.startsWith("entity.")) {
            var key = ForgeRegistries.ENTITY_TYPES.getKey(t);
            String path = key == null ? s : key.getPath();
            StringBuilder b = new StringBuilder();
            for (String w : path.split("_")) b.append(b.length() > 0 ? " " : "").append(w.isEmpty() ? w : Character.toUpperCase(w.charAt(0)) + w.substring(1));
            return b.toString();
        }
        return s;
    }

    /** What they are looking at: what it is and whether it is his (with what it does), or the block. */
    private static List<String> whatIsThat(ServerLevel level, ServerPlayer p) {
        Entity e = lookedAt(p, 48);
        if (e instanceof ItemEntity it) return L("A " + it.getItem().getHoverName().getString() + " on the ground.");
        if (e instanceof ServerPlayer o) return L("That's " + o.getName().getString() + ". A person. Not one of his.");
        if (e != null) {
            String name = nameOf(e.getType());
            List<String> out = new ArrayList<>();
            if (e instanceof Mob m && m.getPersistentData().contains(Units.KIND)) {
                String topic = switch (m.getPersistentData().getString(Units.KIND)) {
                    case "standard", "bearer" -> "standard";
                    case "binder", "clerk", "drummer", "beast" -> m.getPersistentData().getString(Units.KIND);
                    default -> "";
                };
                out.add("One of his: " + name + ".");
                if (LORE.containsKey(topic)) out.add(LORE.get(topic)[0][0]);
                return out;
            }
            String mood = e instanceof Enemy ? "Hostile." : e instanceof LivingEntity ? "Not hostile, by the look of it." : "";
            String hurt = "";
            if (e instanceof LivingEntity l && l.getHealth() < l.getMaxHealth() * 0.5F) hurt = " Hurt.";
            return L("A " + name + ". " + mood + hurt);
        }
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(48)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.BLOCK) return L(level.getBlockState(hit.getBlockPos()).getBlock().getName().getString() + ", about " + Math.round(eye.distanceTo(hit.getLocation())) + " blocks off.");
        return L("I don't see anything in particular. Look at it and ask again.");
    }

    /** Makes the mob they are looking at glow for a few seconds (shows through walls, to everyone). */
    private static List<String> ping(ServerLevel level, ServerPlayer p) {
        Entity e = lookedAt(p, 48);
        if (!(e instanceof LivingEntity l) || e instanceof ServerPlayer) return L("Look at a mob and ask again.");
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        if (now < d.getLong("GroidWispPing")) return L("Not so fast. Give me a few seconds.");
        d.putLong("GroidWispPing", now + 20 * 25);
        l.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 12, 0, false, false));
        return L("Marked.");
    }

    private static final Set<String> MOB_STOP = Set.of("is", "are", "there", "a", "an", "any", "the", "near", "nearby", "me", "around", "here", "do", "you", "see", "can", "spot", "close", "by", "of",
            "some", "anything", "anyone", "anybody", "mob", "monster", "thing", "out", "at", "have", "has", "in", "this", "area", "place", "i", "wisp", "my", "to", "go", "yet", "still", "right", "now");

    /** Is there one of these near them: yes or no, and roughly how many. Never where. */
    private static List<String> mobCheck(ServerLevel level, ServerPlayer p, String text) {
        List<String> q = new ArrayList<>();
        for (String t : WispTalk.tokens(text)) if (!MOB_STOP.contains(t)) q.add(t);
        if (q.isEmpty()) return L("Anything in particular? 'Is there a creeper near me?'");
        Set<EntityType<?>> exact = new HashSet<>(), loose = new HashSet<>();
        for (var e : ForgeRegistries.ENTITY_TYPES.getEntries()) {
            EntityType<?> t = e.getValue();
            if (t == EntityType.PLAYER || t == EntityType.ITEM || t == com.groid.cinematics.lore.helvar.army.HostEntities.WISP.get()) continue;
            String[] words = e.getKey().location().getPath().split("_");
            boolean all = true;
            for (String w : q) {
                boolean hit = false;
                for (String x : words) hit |= WispTalk.same(w, x) || (w.length() >= 4 && x.startsWith(w));
                all &= hit;
            }
            if (!all) continue;
            loose.add(t);
            if (words.length == q.size()) exact.add(t);
        }
        Set<EntityType<?>> types = exact.isEmpty() ? loose : exact;
        if (types.isEmpty()) return L("I don't know anything called '" + String.join(" ", q) + "'.");
        int n = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48), l -> l != p && l.isAlive() && types.contains(l.getType())).size();
        String what = types.size() == 1 ? nameOf(types.iterator().next()) : String.join(" ", q);
        if (n == 0) return L("No. No " + what.toLowerCase() + " within 48 blocks.");
        return L(n == 1 ? "Yes. One." : n <= 4 ? "Yes. A few." : "Yes. Plenty.");
    }

    // ---------------------------------------------------------------- what it knows of Helvar

    private static final Map<String, String[][]> LORE = new HashMap<>();

    private static void lore(String topic, String[] first, String... more) {
        LORE.put(topic, new String[][]{first, more});
    }

    static {
        lore("standard", new String[]{"The Standard-Bearer decides a host. Kill him on the march and it breaks, soul by soul.", "Let him live four minutes and he plants the standard: a camp."},
                "Find the one with the banner and the horn. Everyone else is just furniture.");
        lore("binder", new String[]{"A Binder reads a Summoner Scroll and echoes stand up around it.", "Strike it while it reads and the scroll tears. Watch its grasp: a danger zone under your feet."},
                "They stand at the back of a host, with the Clerk. Archers are in front of them.");
        lore("clerk", new String[]{"The Clerk keeps his ledger. Its soul thread writes you in: break line of sight and it snaps.", "Three entries and you're sentenced. Kill it and your name is struck out."},
                "Die to his soul-drinking and you're ENTERED: a copy of you walks. Strike the copy down to be free.");
        lore("drummer", new String[]{"The Dirge Drummer's beats quicken the host, and every war-beat ends in a volley of arrows.", "Kill him and the host falters."},
                "He stands behind the line with the archers. Get to him early.");
        lore("beast", new String[]{"The Withered Beast slams the ground in a ring. Stay out of the ring, and hit it after the slam."},
                "It's slow on its feet. Keep moving round it, don't trade blows.");
        lore("rider", new String[]{"A Soul Rider hunts one player: you. It comes once his heat on you reaches %d, at night, or any time in the Nether.",
                        "It never loses you. Past 110 blocks it rides the soul road. Fell the horse, then mind the knight."},
                "Its lances and its grave wave are drawn on the ground first. Move before they close. It doesn't start in a base, but it will walk into one.");
        lore("envoy", new String[]{"An envoy is a rogue soul raised for you: at night, if you carry summoner scrolls (held ones count four times).", "Cut its echoes down to break its ward. Then it's open for a few seconds: hit hard."},
                "It blinks. Nothing out-runs it. Don't stand on its seal.");
        lore("clone", new String[]{"Killed by his soul-drinking, you're entered in his ledger. A copy of you, in your gear, hunts you.", "Strike the copy down and you're free: Regeneration and Resistance, and a little XP for whoever did it."},
                "He also reads names in battle. Your soul first, in a big host any name in the book.");
        lore("camp", new String[]{"A camp is a planted Standard with War Banners round it. The ground goes wrong under it.", "Tear down every banner first: the Standard is warded till then. Don't fight on his ground."},
                "Left alone it grows: another banner, a bigger garrison. Past strength three it sends hosts at villages.");
        lore("host", new String[]{"His host musters about 220 blocks off and marches on the nearest village, or on you.", "Go for the Standard-Bearer. The rest follow him down. Each one you break draws more of his attention."},
                "Tiers: legionaries and zombies, then a Drummer and cavalry, then Charred Knights, then revenants and mutants.");
        lore("tithe", new String[]{"Anything that dies near a camp feeds it: the Standard heals, the banners harden, the garrison grows."},
                "Take the banners first, and fight off its ground.");
        lore("hound", new String[]{"Soul Hounds run you down and pounce: put your back to a wall. Their bite is cold.", "Some nights, rarely, there's the Fetching: the world goes dark and hounds are loosed until dawn, or until enough are slain."},
                "A Soul Rider sends two ahead of itself when it's far off.");
        lore("brand", new String[]{"Bearers and envoys keep a piece of your max health with each blow: the Soul-Drawn.", "Kill what holds it and you get it back. Get 100 blocks away and it lifts."},
                "Milk won't cure it.");
        lore("helvar", new String[]{"Helvar was a Builder-era knight who wanted false life, and took it.", "Every undead thing is a wound in the cycle, and the ledger is how he counts them."},
                "I'd keep your name out of it. Mine isn't in it.");
    }

    private static List<String> lore(ServerLevel level, ServerPlayer p, String topic, int stage) {
        String[][] e = LORE.get(topic);
        if (e == null) return L("I don't have much on that.");
        List<String> src = new ArrayList<>();
        if (stage == 0) src.add(e[0][0]);
        else {
            for (int i = 1; i < e[0].length; i++) src.add(e[0][i]);
            src.addAll(List.of(e[1]));
        }
        List<String> out = new ArrayList<>();
        for (String s : src) out.add(s.contains("%d") ? String.format(s, Math.max(1, CineConfig.RIDER_MIN_HEAT.get())) : s);
        if (stage == 0 && topic.equals("hound") && Fetching.active(level.getServer())) out.add(0, "It's happening now. Walls. Light.");
        if (stage == 0 && topic.equals("rider") && SoulRiders.active(level, p) != null) out.add(0, "And one is hunting you right now.");
        return out;
    }

    private static List<String> more(ServerLevel level, ServerPlayer p, Memory m) {
        if (m.last == Intent.LORE && m.stage == 0 && LORE.containsKey(m.slot)) {
            m.stage = 1;
            return lore(level, p, m.slot, 1);
        }
        if (m.last == Intent.LOCATE || m.last == Intent.MOBCHECK || m.last == Intent.THREATS) return L("That's all I can feel. Ask again in a bit; it changes.");
        return L("That's about all I've got on that. Ask me something else?");
    }

    private static List<String> unknown(Parse parse, Memory m) {
        m.lost++;
        if (parse.guess() != null) return L("Did you mean '" + label(parse.guess()) + "'? Say that and I'll answer.");
        if (m.lost >= 2) {
            m.lost = 0;
            return L("I'm just a wisp; I know a few things. 'Wisp, help' lists them.");
        }
        return L("Not sure what you mean. 'Wisp, help' lists what I know.");
    }

    private static String label(Intent i) {
        return switch (i) {
            case HEAT -> "heat";
            case GRAVE -> "where is my grave";
            case HOME -> "where is my bed";
            case MOBCHECK -> "is there a creeper near me";
            case FETCH -> "fetch that";
            case COME -> "come back";
            case THREATS -> "is it safe";
            case TIME -> "what time is it";
            case WEATHER -> "weather";
            case HELP -> "help";
            case JOKE -> "tell me a joke";
            case STAY -> "stay";
            case WHATISTHAT -> "what is that";
            case LOCATE -> "where is the nearest village";
            default -> i.name().toLowerCase().replace('_', ' ');
        };
    }
}
