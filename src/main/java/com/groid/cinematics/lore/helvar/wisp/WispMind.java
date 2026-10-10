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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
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
    }

    private static final Map<UUID, Memory> MEM = new HashMap<>();
    private static final String LOOKED = "GroidWispLookAt";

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
        Intent in = parse.intent();

        if (in == Intent.GO_AWAY || in == Intent.NEVER || in == Intent.GOODBYE) {             // they want it gone: no fuss, nothing to raise for it
            Wisp w = Wisps.existing(level, p);
            if (in == Intent.GO_AWAY) Wisps.setMood(p, Wisps.Mood.QUIET);
            if (in == Intent.NEVER) Wisps.setMood(p, Wisps.Mood.OFF);
            if (w != null)
                w.dismiss(in == Intent.GOODBYE ? Wisps.goodbye(level.random)
                        : in == Intent.NEVER ? "Understood. Call me by name if you change your mind."
                        : "Understood. I'll only come for real trouble. Click me then and I'll stay.");
            return;
        }

        if (mood == Wisps.Mood.OFF) Wisps.setMood(p, Wisps.Mood.NORMAL);
        Wisp w = Wisps.attend(p);
        if (w == null) return;
        String extra = Wisps.engage(w, p, true);
        List<String> out = answer(level, p, w, parse, m);
        m.last = in;
        m.slot = parse.slot();
        if (out == null) out = new ArrayList<>();
        if (extra != null) out.add(extra);
        if (!out.isEmpty()) w.reply(out);
    }

    private static List<String> L(String... s) {
        return new ArrayList<>(List.of(s));
    }

    private static List<String> answer(ServerLevel level, ServerPlayer p, Wisp w, Parse parse, Memory m) {
        Wisps.Mood mood = Wisps.mood(p);
        if (parse.intent() != Intent.MORE && parse.intent() != Intent.UNKNOWN) m.stage = 0;
        if (parse.intent() != Intent.UNKNOWN) m.lost = 0;
        switch (parse.intent()) {
            case HELLO:
                return L(mood == Wisps.Mood.FOND ? "Hello, you! Ask me anything. Well, not anything." : "Hello. Ask me things: 'wisp, help'.");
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
                return grave(p);
            case HOME:
                return home(level, p);
            case LOCATE:
                return locate(level, p, parse.slot());
            case SENSE:
                return sense(level, p);
            case THREATS:
                return threats(level, p);
            case TIME:
                return time(level);
            case WEATHER:
                return weather(level);
            case HELP:
                return L("Say 'wisp' and ask: heat, grave, home, time, weather, what's around, is it safe, where's a village.",
                        "Or what's a binder, rider, camp, host, clone. 'What is this' tells you about what you hold.",
                        "'Stay' keeps me close. 'Go away' sends me off, and then I only come for real trouble.");
            case JOKE:
                return L(Wisps.IDLE[w.getRandom().nextInt(Wisps.IDLE.length)]);
            case WHO:
                return L("A wisp. A small light, and not in his ledger.", "A soul he never wrote down, I think. I'd like to keep it that way.");
            case HOWRU:
                return L(w.getRandom().nextBoolean() ? "Glowing, thanks. You?" : "Can't complain. I'm a light; the bar is low.");
            case HELD:
                return held(p);
            case MORE:
                return more(level, p, m);
            case LORE:
                return lore(level, p, parse.slot(), 0);
            default:
                return unknown(parse, m);
        }
    }

    // ---------------------------------------------------------------- what it knows of the world

    private static List<String> grave(ServerPlayer p) {
        Wisps.Grave g = Wisps.grave(p);
        if (g == null) return L("No grave that I know of. You haven't died on my watch.");
        String where = Wisps.where(p, g.dim(), g.at());
        return L(where == null ? "Your things are close by. Look around; I'd start near where you fell." : "Your things are " + where + ".");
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

    /** What is around them: a spawner, an unlooted chest, hostile things (his are counted separately). */
    private static List<String> sense(ServerLevel level, ServerPlayer p) {
        if (!CineConfig.WISP_SENSES.get()) return L("I'm not feeling around today.");
        Wisps.Found f = Wisps.scan(level, p, 32);
        List<String> out = new ArrayList<>();
        if (f.hostile() > 0) out.add(f.hostile() + " hostile thing" + (f.hostile() == 1 ? "" : "s") + " within 24 blocks.");
        if (f.spawner() != null) out.add("A spawner, " + Wisps.rel(p, f.spawner()) + ". Torches, then smash it.");
        if (f.loot() != null) out.add("An unlooted chest, " + Wisps.rel(p, f.loot()) + ".");
        if (out.isEmpty()) out.add("Nothing hidden and nothing stirring within 32 blocks, as far as I can feel.");
        return out;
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
        if (CineConfig.WISP_SENSES.get()) {
            int h = Wisps.scan(level, p, 8).hostile();
            if (h > 0) out.add(h + " hostile thing" + (h == 1 ? "" : "s") + " within 24 blocks.");
        }
        if (out.isEmpty()) out.add("Nothing I can feel. For now.");
        return out.size() > 3 ? new ArrayList<>(out.subList(0, 3)) : out;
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

    private static List<String> held(ServerPlayer p) {
        ItemStack s = p.getMainHandItem();
        if (s.isEmpty()) return L("Your hand is empty. I admire the minimalism.");
        List<String> out = L("That's " + s.getHoverName().getString() + (s.getCount() > 1 ? ", " + s.getCount() + " of them." : "."));
        if (s.isDamageableItem()) {
            int left = Math.round(100F * (s.getMaxDamage() - s.getDamageValue()) / s.getMaxDamage());
            out.add(left + "% left in it" + (s.isEnchanted() ? ", and it's enchanted." : "."));
        } else if (s.isEnchanted()) out.add("It's enchanted.");
        var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem());
        if (key != null && key.getPath().contains("summoner_scroll")) out.add("It's his handwriting. Carry them at night and an envoy comes for you.");
        return out;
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
        lore("scroll", new String[]{"Summoner Scrolls are souls he put on parchment. Whoever uses one is one of his Binders.", "Carry them at night and an envoy comes for you. Hold one, and it's four times as likely."},
                "A Sanctum sends one at once if you walk in carrying them.");
        lore("brand", new String[]{"Bearers and envoys keep a piece of your max health with each blow: the Soul-Drawn.", "Kill what holds it and you get it back. Get 100 blocks away and it lifts."},
                "Milk won't cure it.");
        lore("helvar", new String[]{"Helvar was a Builder-era knight who wanted false life, and took it.", "Every undead thing is a wound in the cycle, and the ledger is how he counts them."},
                "I'd keep your name out of it. Mine isn't in it.");
    }

    private static List<String> lore(ServerLevel level, ServerPlayer p, String topic, int stage) {
        String[][] e = LORE.get(topic);
        if (e == null) return L("I don't have much on that.");
        String[] src = stage == 0 ? e[0] : e[1];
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
        if (m.last == Intent.LOCATE || m.last == Intent.SENSE || m.last == Intent.THREATS) return L("That's all I can feel. Ask again in a bit; it changes.");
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
            case SENSE -> "what's around";
            case THREATS -> "is it safe";
            case TIME -> "what time is it";
            case WEATHER -> "weather";
            case HELP -> "help";
            case JOKE -> "tell me a joke";
            case STAY -> "stay";
            case HELD -> "what is this";
            case LOCATE -> "where is the nearest village";
            default -> i.name().toLowerCase().replace('_', ' ');
        };
    }
}
